package xyz.marsavic.gfxlab.graphics3d.cameras;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.random.sampling.Sampler;
import xyz.marsavic.utils.Hash;
import xyz.marsavic.utils.Numeric;


/**
 * Like ThinLens, but the starting points of the rays on the plane of the lens have the normal distribution, with the
 * standard deviation standardDeviation in each coordinate. The blurred image of a point has no sharp edge.
 */
public record ThinLensGaussian(
		double k,
		double focalDistance,
		double standardDeviation
) implements Camera {
	
	private static final Hash HASH = new Hash(0xAE782B16FDABA5D1L);
	
	
	/** The camera with the field of view angle (in turns), as in Perspective.fov. */
	public static ThinLensGaussian fov(double angle, double focalDistance, double standardDeviation) {
		return new ThinLensGaussian(Numeric.tanT(angle / 2), focalDistance, standardDeviation);
	}
	
	
	@Override
	public Ray exitingRay(Vector sensorPosition) {
		// The focal plane point seen from the sensor position, and a random lens point
		Vec3 q = Vec3.yp(1, sensorPosition.mul(k)).mul(focalDistance);
		Vec3 p = Vec3.yp(0, new Sampler(HASH.add(sensorPosition)).vectorGaussian(standardDeviation));
		return Ray.pq(p, q);
	}
	
}
