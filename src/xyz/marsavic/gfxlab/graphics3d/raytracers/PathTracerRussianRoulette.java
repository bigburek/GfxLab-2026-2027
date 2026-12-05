package xyz.marsavic.gfxlab.graphics3d.raytracers;

import xyz.marsavic.functions.F0;
import xyz.marsavic.functions.F1;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.utils.Hash;


/**
 * PathTracer with Russian roulette instead of a maximal depth. After minDepth bounces, a path continues with the
 * probability q, the largest component of the color given by the BSDF (but at most 0.95, so that every path ends), and
 * the light it brings is divided by q. The expected value is the same as without the roulette: no light is lost, and
 * the paths that carry little light are mostly ended early.
 */
public class PathTracerRussianRoulette extends RayTracer {
	
	private static final Hash HASH = new Hash(0x3B9F0E2D71C85A64L);
	private static final double EPSILON = 1e-9;
	private static final double Q_MAX = 0.95;
	
	private final int minDepth;
	
	
	public PathTracerRussianRoulette(F0<F1<Scene, Double>> ffSceneT, int minDepth) {
		super(ffSceneT);
		this.minDepth = minDepth;
	}
	
	
	@Override
	protected Color sample(Scene scene, Ray ray) {
		return radiance(scene.solid(), ray, 0, HASH.add(ray));
	}
	
	
	/** The light coming along the ray, which is the depth-th ray of the path. */
	private Color radiance(Solid solid, Ray ray, int depth, Hash hash) {
		Hit hit = solid.firstHit(ray, EPSILON);
		Material material = hit.material();
		Color result = material.emittance();
		
		if (hit.t() != Double.POSITIVE_INFINITY) {
			Hash hashDepth = hash.add(depth);
			BSDF.Result bsdfResult =
					material.bsdf().sample(hit.n_(), ray.d().inverse(), hashDepth.add(0));
			Color c = bsdfResult.color();
			
			if (c.notZero()) {
				// The probability to continue
				double q = depth < minDepth ? 1 : Math.min(c.max(), Q_MAX);
				if (hashDepth.add(1).getDouble() < q) {
					Ray rayScattered = Ray.pd(ray.at(hit.t()), bsdfResult.out());
					Color rO = radiance(solid, rayScattered, depth + 1, hash);
					result = result.add(rO.mul(c.div(q)));
				}
			}
		}
		
		return result;
	}
	
}
