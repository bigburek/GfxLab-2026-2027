package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.functions.F1;
import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFixed;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.gfxlab.graphics3d.cameras.Perspective;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracerIterative;
import xyz.marsavic.gfxlab.graphics3d.solids.Ball;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlDoubleRange.Scale;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;
import xyz.marsavic.utils.Numeric;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


public record Oranges(
		Camera base,
		@ControlDoubleRange(p = 0, q = 1, scale = Scale.CYCLIC)
		double phiY,
		@ControlDoubleRange(p = 0, q = 1, scale = Scale.LINEAR)
		double kSpecular,
		@ControlDoubleRange(p = 1, q = 1e5, scale = Scale.EXPONENTIAL)
		double shininess
) implements FFSceneT {
	
	public Solid solid() {
		Collection<Solid> solids = new ArrayList<>();

		int n = 4;
		double sqrt3 = Math.sqrt(3);
		
		Vec3 dI = xyz(1.0, 0.0, 0.0);
		Vec3 dJ = xyz(0.5, sqrt3/2, 0.0);
		Vec3 dK = xyz(0.5, 1.0/(2*sqrt3), Math.sqrt(2.0/3.0));
		
		Vec3 o = dI.add(dJ.add(dK)).mul((n-1)/4.0);
		
		double d = 1.6 / n;
		
		Material mMatte = new Material(Phong.matte(0.8 * (1 - kSpecular)).specular(Color.gray(0.8 * kSpecular)).shininess(shininess));

		for (int i = 0; i < n; i++) {
			for (int j = 0; i+j < n; j++) {
				for (int k = 0; i+j+k < n; k++) {
					Vec3 c = dI.mul(i).add(dJ.mul(j)).add(dK.mul(k)).sub(o).mul(d).sub(Vec3.EZ.mul(1-d/2-d*o.z()));
					solids.add(Ball.cr(c, d/2,
							v -> Numeric.mod(v.dot(Vector.xy(3, 2))) < 0.2 ?
									Material.light(Color.oklch(0.75, 0.12, v.y())) :
									mMatte
					));
				}
			}
		}
		
		Collections.addAll(solids,
				HalfSpace.pn(xyz(0, 0, -1), xyz(0, 0, 1), mMatte)
		);
		
		return Group.of(solids);		
	}
	
	
	@Override
	public F1<Camera, Double> fCameraT() {
		Camera camera = new TransformedCamera(
				base,
				Affine3.IDENTITY
						.then(Affine3.rotationAboutX(-0.025))
						.then(Affine3.translation(xyz(0, -3, 0)))
						.then(Affine3.rotationAboutX(-0.04))
		);
		
		return t -> new TransformedCamera(
				camera,
				Affine3.rotationAboutZ(-(phiY + Math.exp(t)))
		);
	}

	
	// ================================================================================================================

	
	static void main() { App.run(); }
//	static void main() { Benchmark.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(PathTracerIterative.class,
										e(Oranges.class,
												e(Perspective.class, e(1.0 / 3)),
												e(0.11),
												e(0.0),
												e(128.0)
										),
										e(16)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(1, 640, 640)),
								e(true),								
								e(false),								
								e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
						),
						e(ToneMapping2.class,
								e(AutoSoft.class, e(0x1p-4), e(1.0))
						)
				);
	}
	

	// Benchmark results: 3.60, 3.85
	public static ElementF<Animation> setupBenchmark() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFixed.constructor(100)),
								e(PathTracerIterative.class,
										e(Oranges.class,
												e(Perspective.class, e(1.0 / 3)),
												e(0.11)
										),
										e(16)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(1, 640, 640)),
								e(true),								
								e(false),								
								e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
						),
						e(ToneMapping2.class,
								e(AutoSoft.class, e(0x1p-4), e(1.0))
						)
				);
	}
	
}
