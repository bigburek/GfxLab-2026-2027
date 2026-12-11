package xyz.marsavic.gfxlab.graphics3d.cameras;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.random.sampling.Sampler;
import xyz.marsavic.utils.Hash;
import xyz.marsavic.utils.Numeric;


/**
 * A camera with a thin lens of radius lensRadius at the origin, in the plane y = 0, focused on the plane
 * y = focalDistance. The sensor position p sees the same point of the focal plane as the perspective camera with the
 * same k, so the points of that plane are sharp, and the other points are blurred (depth of field). Each ray starts at
 * a random point uniformly distributed on the lens.
 */
public record ThinLens(
		@ControlDoubleRange(p = 0.01, q = 100, scale = ControlDoubleRange.Scale.EXPONENTIAL)
		double k,
		@ControlDoubleRange(p = 0.01, q = 100, scale = ControlDoubleRange.Scale.EXPONENTIAL)
		double focalDistance,
		@ControlDoubleRange(p = 0.01, q = 100, scale = ControlDoubleRange.Scale.EXPONENTIAL)
		double lensRadius
) implements Camera {
	
	private static final Hash HASH = new Hash(0x3D8DFF56C147DB5EL);
	
	
	/** The thin lens camera with the field of view angle (in turns), as in Perspective.fov. */
	public static ThinLens fov(double angle, double focalDistance, double lensRadius) {
		return new ThinLens(Numeric.tanT(angle / 2), focalDistance, lensRadius);
	}
	
	
	@Override
	public Ray exitingRay(Vector sensorPosition) {
		// The focal plane point seen from the sensor position, and a random lens point
		Vec3 q = Vec3.yp(1, sensorPosition.mul(k)).mul(focalDistance);
		Vec3 p = Vec3.yp(0, new Sampler(HASH.add(sensorPosition)).vectorUniformInDisk(lensRadius));
		return Ray.pq(p, q);
	}
	
}
