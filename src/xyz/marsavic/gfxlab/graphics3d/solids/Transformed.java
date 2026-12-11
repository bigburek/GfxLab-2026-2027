package xyz.marsavic.gfxlab.graphics3d.solids;

import xyz.marsavic.gfxlab.graphics3d.Hit;
import xyz.marsavic.gfxlab.graphics3d.Ray;
import xyz.marsavic.gfxlab.graphics3d.Solid;
import xyz.marsavic.gfxlab.math.Affine3;

/**
 * The solid transformed by the affine transformation t. A ray is transformed into the space of the solid by the inverse
 * transformation, which preserves the times of the hits, and the normal back by the transposed inverse.
 */
public class Transformed implements Solid {
	private final Solid solid;
	
	private final Affine3 tInv, tInvT;
	
	
	
	public Transformed(Solid solid, Affine3 t) {
		this.solid = solid;
		
		tInv = t.inverse();
		tInvT = tInv.transpose();
	}
	
	
	@Override
	public Hit firstHit(Ray ray, double afterTime) {
		Ray rayO = ray.transformed(tInv);
		Hit hitO = solid.firstHit(rayO, afterTime);
		return hitO.withN(tInvT.at(hitO.n()));
	}
	
	
	@Override
	public boolean hitBetween(Ray ray, double afterTime, double beforeTime) {
		Ray rayO = ray.transformed(tInv);
		return solid.hitBetween(rayO, afterTime, beforeTime);
	}
	
}
