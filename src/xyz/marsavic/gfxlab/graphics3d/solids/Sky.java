package xyz.marsavic.gfxlab.graphics3d.solids;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.graphics3d.Hit;
import xyz.marsavic.gfxlab.graphics3d.Material;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.graphics3d.Solid;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.utils.Numeric;


/**
 * The sky at infinity. It contains no points, and a ray that misses all the other solids hits it at infinity. The light
 * it emits depends only on the direction of the ray. It changes linearly with the height of the direction, from the
 * color horizon at the horizon to the color zenith at the zenith (below the horizon it is horizon). The sun is a disk of
 * the angular radius sunRadius (in turns) around the direction sunDirection. It is given by the light sunIrradiance it
 * gives to a surface facing it, so that its brightness does not depend on its size. In a group, the sky must be the
 * last solid, since the group takes the last of simultaneous hits.
 */
public class Sky implements Solid {

	private final Color zenith, horizon;
	private final Vec3 sun_;                  // The direction towards the sun, normalized
	private final double cosSunRadius;
	private final Color sunRadiance;


	public Sky(Color zenith, Color horizon, Vec3 sunDirection, double sunRadius,
	           Color sunIrradiance) {
		this.zenith = zenith;
		this.horizon = horizon;
		sun_ = sunDirection.normalized_();
		cosSunRadius = Numeric.cosT(sunRadius);
		double sinSunRadius = Numeric.sinT(sunRadius);
		// A disk of angular radius a has the projected solid angle sin^2 a (in units of pi sr).
		sunRadiance = sunIrradiance.div(sinSunRadius * sinSunRadius);
	}


	/**
	 * A clear sky, bluer at the zenith than at the horizon, with a white sun in the direction sunDirection, of the
	 * angular radius sunRadius (in turns).
	 */
	public static Sky clear(Vec3 sunDirection, double sunRadius) {
		return new Sky(Color.hsb(0.6, 0.5, 0.6), Color.hsb(0.6, 0.2, 0.9),
				sunDirection, sunRadius, Color.gray(2));
	}


	/** The light emitted by the sky in the direction opposite to d, seen by a ray with the direction d. */
	public Color emittance(Vec3 d) {
		Vec3 d_ = d.normalized_();
		Color c = Color.lerp(horizon, zenith, Math.max(d_.z(), 0));
		return d_.dot(sun_) >= cosSunRadius ? c.add(sunRadiance) : c;
	}


	@Override
	public Hit firstHit(Ray ray, double afterTime) {
		return new HitSky(Hit.AtPositiveInfinity.axisAlignedGoingIn(ray.d()), ray.d());
	}


	/** The hit at infinity, entering the sky, with the light of the sky seen in the direction d. */
	private class HitSky implements Hit {
		private final Hit hitAtInfinity;
		private final Vec3 d;

		HitSky(Hit hitAtInfinity, Vec3 d) {
			this.hitAtInfinity = hitAtInfinity;
			this.d = d;
		}

		@Override public double   t       () { return hitAtInfinity.t(); }
		@Override public Vec3     n       () { return hitAtInfinity.n(); }
		@Override public Vector   uv      () { return hitAtInfinity.uv(); }
		@Override public Material material() { return Material.light(emittance(d)); }
	}

}
