package xyz.marsavic.gfxlab.graphics3d;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.math.GeometryUtils;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.utils.Hash;

import java.util.random.RandomGenerator;

/**
 * Random points and directions with various distributions, determined by a hash. Each nested class samples one
 * distribution in several ways, and the static methods of Sampling call the fastest of them.
 * <p>
 * The name of a method says how it samples:
 * <ul>
 *   <li>phi... — by the inverse distribution function; the name lists the uniformly distributed quantities: phi the
 *       azimuth, R the distance from the center, Z the coordinate along the axis, and Sqr the square of the previous
 *       quantity;</li>
 *   <li>rejection — a point uniformly distributed in the square or the cube around the disk or the ball, chosen again
 *       until it falls inside;</li>
 *   <li>from... — a transformed sample of another distribution, obtained by the fastest method for it.</li>
 * </ul>
 * The suffix N means that the given normal must be normalized, and the suffix _ that the result is normalized. A
 * direction without the suffix _ is a vector of any length. All the distributions are tested (Kolmogorov-Smirnov tests
 * of the azimuth, of the cosine of the angle to the axis, and of the distance from the center; 10^6 samples each).
 */
public class Sampling {

	private Sampling() {}


	/** A unit vector uniformly distributed on the unit circle. */
	public static Vector circleUniform_(Hash hash)             { return CircleUniform.fromDisk_(hash); }

	/** A point uniformly distributed in the unit disk. */
	public static Vector diskUniform(Hash hash)                { return DiskUniform.rejection(hash); }

	/** A unit vector uniformly distributed on the unit sphere. */
	public static Vec3 sphereUniform_(Hash hash)               { return SphereUniform.fromDisk_(hash); }

	/** A point uniformly distributed in the unit ball. */
	public static Vec3 ballUniform(Hash hash)                  { return BallUniform.fromSphere(hash); }

	/** A unit vector uniformly distributed over the hemisphere around n. */
	public static Vec3 hemisphereUniform_(Vec3 n, Hash hash)   { return HemisphereUniform.fromDisk_(n, hash); }

	/** A direction distributed over the hemisphere around n, with the density proportional to the cosine of the angle to n. */
	public static Vec3 hemisphereCosine(Vec3 n, Hash hash)     { return HemisphereCosine.fromSphere(n, hash); }

	/** A direction distributed over the hemisphere around n_, with the density proportional to the cosine of the angle to n_. */
	public static Vec3 hemisphereCosineN(Vec3 n_, Hash hash)   { return HemisphereCosine.fromSphereN(n_, hash); }

	/** A unit vector distributed over the hemisphere around n_, with the density proportional to the cosine of the angle to n_. */
	public static Vec3 hemisphereCosineN_(Vec3 n_, Hash hash)  { return HemisphereCosine.fromDiskN_(n_, hash); }



	/** The uniform distribution on the unit circle. */
	public static class CircleUniform {

		/** The azimuth uniformly distributed. */
		public static Vector phi_(Hash hash) {
			double u0 = hash.getDouble();

			return Vector.polar(u0);
		}


		/** A point uniformly distributed in the unit disk, normalized. */
		public static Vector fromDisk_(Hash hash) {
			return diskUniform(hash).normalized();
		}

	}


	/** The uniform distribution in the unit disk. */
	public static class DiskUniform {

		/** The square of the distance from the center uniformly distributed in [0, 1], and the azimuth. */
		public static Vector phiRSqr(Hash hash) {
			double u0 = hash.getDouble();
			double u1 = hash.add(0).getDouble();

			return Vector.polar(Math.sqrt(u0), u1);
		}


		/** A point uniformly distributed in the square [-1, 1]^2, chosen again until it falls in the disk. */
		public static Vector rejection(Hash hash) {
			RandomGenerator rng = hash.rng();
			Vector v;
			do {
				v = Vector.random(rng).ZOtoMP();
			} while (v.lengthSquared() > 1);
			return v;
		}

	}


	/** The uniform distribution on the unit sphere. */
	public static class SphereUniform {

		/** The coordinate z uniformly distributed in [-1, 1] (Archimedes), and the azimuth. */
		public static Vec3 phiZ_(Hash hash) {
			double u0 = hash.getDouble();
			double u1 = hash.add(0).getDouble();

			double z = 2 * u0 - 1;
			return Vec3.polar(u1, Math.sqrt(1 - z * z), z);
		}


		/**
		 * A point p uniformly distributed in the unit disk, mapped to the sphere (Marsaglia): the azimuth of p, and
		 * z = 1 - 2 |p|^2, which is uniformly distributed in [-1, 1].
		 */
		public static Vec3 fromDisk_(Hash hash) {
			Vector p = diskUniform(hash);
			double s = p.lengthSquared();
			return Vec3.zp(1 - 2 * s, p.mul(2 * Math.sqrt(1 - s)));
		}


		/** A point uniformly distributed in the unit ball, normalized. */
		public static Vec3 fromBall_(Hash hash) {
			return ballUniform(hash).normalized_();
		}


		/** A vector with independent standard normal coordinates (its density depends only on its length), normalized. */
		public static Vec3 fromGaussian_(Hash hash) {
			RandomGenerator rng = hash.rng();
			return Vec3.xyz(rng.nextGaussian(), rng.nextGaussian(), rng.nextGaussian()).normalized_();
		}

	}


	/** The uniform distribution in the unit ball. */
	public static class BallUniform {

		/** A point uniformly distributed in the cube [-1, 1]^3, chosen again until it falls in the ball. */
		public static Vec3 rejection(Hash hash) {
			RandomGenerator rng = hash.rng();
			Vec3 v;
			do {
				v = Vec3.random(rng).ZOtoMP();
			} while (v.lengthSquared() > 1);
			return v;
		}


		/**
		 * A unit vector uniformly distributed on the sphere, multiplied by r such that r^3 is uniformly distributed in
		 * [0, 1].
		 */
		public static Vec3 fromSphere(Hash hash) {
			double u0 = hash.getDouble();

			return sphereUniform_(hash.add(0)).mul(Math.cbrt(u0));
		}

	}


	/** The uniform distribution of directions over the hemisphere around a vector n. */
	public static class HemisphereUniform {

		/**
		 * The coordinate z uniformly distributed in [0, 1] (Archimedes), and the azimuth. The result is inverted if it is
		 * not on the side of n.
		 */
		public static Vec3 phiZ_(Vec3 n, Hash hash) {
			double u0 = hash.getDouble();
			double u1 = hash.add(0).getDouble();

			Vec3 v = Vec3.polar(u1, Math.sqrt(1 - u0 * u0), u0);
			return v.mul(Math.copySign(1, v.dot(n)));
		}


		/**
		 * A point p uniformly distributed in the unit disk, mapped to the hemisphere z >= 0: the azimuth of p, and
		 * z = 1 - |p|^2, which is uniformly distributed in [0, 1]. The result is inverted if it is not on the side of n.
		 */
		public static Vec3 fromDisk_(Vec3 n, Hash hash) {
			Vector p = diskUniform(hash);
			double s = p.lengthSquared();
			Vec3 v = Vec3.zp(1 - s, p.mul(Math.sqrt(2 - s)));
			return v.mul(Math.copySign(1, v.dot(n)));
		}


		/** A unit vector uniformly distributed on the sphere, inverted if it is not on the side of n. */
		public static Vec3 fromSphere_(Vec3 n, Hash hash) {
			Vec3 v = sphereUniform_(hash);
			return v.mul(Math.copySign(1, v.dot(n)));
		}


		/** A point uniformly distributed in the unit ball, inverted if it is not on the side of n. */
		public static Vec3 fromBall(Vec3 n, Hash hash) {
			Vec3 v = ballUniform(hash);
			return v.mul(Math.copySign(1, v.dot(n)));
		}

	}


	/**
	 * The distribution of directions over the hemisphere around a vector n, with the density proportional to the cosine
	 * of the angle to n.
	 */
	public static class HemisphereCosine {

		/**
		 * The square of the cosine of the angle to n uniformly distributed in [0, 1], and the azimuth. The result has the
		 * length |n|.
		 */
		public static Vec3 phiZSqr(Vec3 n, Hash hash) {
			double u0 = hash.getDouble();
			double u1 = hash.add(0).getDouble();

			Vec3 v = Vec3.polar(u1, Math.sqrt(1 - u0), Math.sqrt(u0));
			return GeometryUtils.orthogonalBasis(n).at(v);
		}


		/** The square of the cosine of the angle to n_ uniformly distributed in [0, 1], and the azimuth. */
		public static Vec3 phiZSqrN_(Vec3 n_, Hash hash) {
			double u0 = hash.getDouble();
			double u1 = hash.add(0).getDouble();

			Vec3 v = Vec3.polar(u1, Math.sqrt(1 - u0), Math.sqrt(u0));
			return GeometryUtils.orthonormalBasis_(n_).at(v);
		}


		/** A point uniformly distributed in the unit disk, raised to the hemisphere (Malley). */
		public static Vec3 fromDiskN_(Vec3 n_, Hash hash) {
			Vector p = diskUniform(hash);
			return GeometryUtils.orthonormalBasis_(n_).at(Vec3.zp(Math.sqrt(1 - p.lengthSquared()), p));
		}


		/** A point uniformly distributed on the sphere with the radius |n|, moved by n. */
		public static Vec3 fromSphere(Vec3 n, Hash hash) {
			return sphereUniform_(hash).mul(n.length()).add(n);
		}


		/** A point uniformly distributed on the unit sphere, moved by n_. */
		public static Vec3 fromSphereN(Vec3 n_, Hash hash) {
			return sphereUniform_(hash).add(n_);
		}


		/** A point uniformly distributed on the unit sphere, moved by n_, normalized. */
		public static Vec3 fromSphereN_(Vec3 n_, Hash hash) {
			return fromSphereN(n_, hash).normalized_();
		}

	}

}
