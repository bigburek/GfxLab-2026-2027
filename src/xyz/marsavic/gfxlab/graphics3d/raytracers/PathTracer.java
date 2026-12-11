package xyz.marsavic.gfxlab.graphics3d.raytracers;

import xyz.marsavic.functions.F0;
import xyz.marsavic.functions.F1;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.utils.Hash;


/**
 * The path tracer: the light coming along a ray is the light emitted by the hit surface, plus the light coming along
 * one ray scattered from the hit point, in a direction chosen by the BSDF, multiplied by the color the BSDF gives. The
 * recursion stops at the depth maxDepth, or when the ray misses all the solids.
 */
public class PathTracer extends RayTracer {
	
	private static final Hash HASH = new Hash(0xDC10BE5196ABD097L);
	private static final double EPSILON = 1e-9;
	
	private final int maxDepth;
	
	
	public PathTracer(F0<F1<Scene, Double>> ffSceneT, int maxDepth) {
		super(ffSceneT);
		this.maxDepth = maxDepth;
	}

	
	public PathTracer(F0<F1<Scene, Double>> ffSceneT) {
		this(ffSceneT, 16);
	}
	

	@Override
	protected Color sample(Scene scene, Ray ray) {
		return radiance(scene.solid(), ray, maxDepth, HASH.add(ray));
	}
	
	
	/**
	 * The light coming along the ray. The random numbers come from hash.add(depthRemaining), different for each bounce,
	 * so that the directions chosen at different bounces are independent.
	 */
	private Color radiance(Solid solid, Ray ray, int depthRemaining, Hash hash) {
		if (depthRemaining <= 0) return Color.BLACK;
		
		Hit hit = solid.firstHit(ray, EPSILON);
		Material material = hit.material();
		Color result = material.emittance();
		
		if (hit.t() != Double.POSITIVE_INFINITY) {
			Vec3 i = ray.d().inverse();                 // Incoming direction
			Vec3 n_ = hit.n_();                         // Normalized normal at the hit point
			BSDF.Result bsdfResult = material.bsdf().sample(n_, i, hash.add(depthRemaining));
			
			if (bsdfResult.color().notZero()) {
				Vec3 p = ray.at(hit.t());               // Point of collision
				Ray rayScattered = Ray.pd(p, bsdfResult.out());
				Color rO = radiance(solid, rayScattered, depthRemaining - 1, hash);
				Color rI = rO.mul(bsdfResult.color());
				result = result.add(rI);
			}
		}
		
		return result;
	}
	
}
