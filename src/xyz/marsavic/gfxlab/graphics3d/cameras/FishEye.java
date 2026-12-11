package xyz.marsavic.gfxlab.graphics3d.cameras;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.math.Vec3;

/**
 * A fisheye camera at the origin, looking in the direction of y. The sensor position at the distance r from the
 * center maps to the ray at the angle k r (in turns) from the y axis (the equidistant projection).
 */
public record FishEye(
		double k
) implements Camera {
	
	@Override
	public Ray exitingRay(Vector sensorPosition) {
		double phi = sensorPosition.angle();
		double r = sensorPosition.length();
		double theta = k * r;
		
		Vector v = Vector.polar(1, theta);
		
		return Ray.pd(Vec3.ZERO, Vec3.yp(v.x(), Vector.polar(v.y(), phi)));
	}
}
