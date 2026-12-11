package xyz.marsavic.gfxlab.graphics3d.cameras;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.math.Vec3;


/**
 * A camera with parallel rays in the direction of y. The sensor position p maps to the ray starting at the point
 * (p k) of the plane y = 0 (with x and z from p k), so the visible part of that plane is the square [-k, k]^2.
 */
public record Orthographic(
		double k
) implements Camera {
	
	@Override
	public Ray exitingRay(Vector sensorPosition) {
		return Ray.pd(
				Vec3.yp(0.0, sensorPosition.mul(k)),
				Vec3.EY
		);
	}
	
}
