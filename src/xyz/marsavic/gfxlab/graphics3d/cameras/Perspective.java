package xyz.marsavic.gfxlab.graphics3d.cameras;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.utils.Numeric;


/**
 * A camera at the origin, looking in the direction of y. The sensor position p maps to the ray in the direction
 * (p k, 1) (with x and z from p k), so the sensor is the square [-k, k]^2 at the distance 1 from the camera.
 */
public record Perspective(
	double k
) implements Camera {
	
	/** The default camera looks in the direction of +y, with x to the right and z up (the sensor position (x, y) maps to the direction (x, 1, y)). */
	public static final Perspective DEFAULT = new Perspective(1);
	
	/** The perspective camera with the given field of view angle (in turns), measured across the sensor square. */
	public static Perspective fov(double angle) {
		return new Perspective(Numeric.tanT(angle / 2));
	}

	
	@Override
	public Ray exitingRay(Vector p) {
		return Ray.pd(Vec3.ZERO, Vec3.yp(1, p.mul(k)));
	}
}
