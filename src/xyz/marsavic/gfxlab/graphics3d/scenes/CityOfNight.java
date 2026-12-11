package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFixed;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.FFSceneT;
import xyz.marsavic.gfxlab.graphics3d.Material;
import xyz.marsavic.gfxlab.graphics3d.Solid;
import xyz.marsavic.gfxlab.graphics3d.cameras.ThinLens;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracer;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracerIterative;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracerRussianRoulette;
import xyz.marsavic.gfxlab.graphics3d.solids.Box;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlInteger;
import xyz.marsavic.random.sampling.Sampler;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import java.util.ArrayList;
import java.util.List;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;

public record CityOfNight(
	Boxes boxes,
	Camera camera
) implements FFSceneT {
	
	
	public static class Boxes {
		
		final List<Box> boxes;
		
		
		public Boxes(
				@ControlInteger(p = 0, q = 200, qIncluded = true)
				int n,
				Hash hash
		) {
			Sampler sampler = new Sampler(hash);
	
			List <xyz.marsavic.geometry.Box> boxes2D = new ArrayList<>();
			boxes = new ArrayList<>();		
			
			int nTrials = 0;
			while (boxes2D.size() < n && nTrials < 10000) {
				nTrials++;
				Vector c = sampler.vectorUniformInBox(xyz.marsavic.geometry.Box.cr(3));
				Vector r = Vector.xy(sampler.doubleUniformPQ(0.05, 0.5), sampler.doubleUniformPQ(0.05, 0.5));
				xyz.marsavic.geometry.Box bCandidate = xyz.marsavic.geometry.Box.cr(c, r);
				
				if (boxes2D.stream().noneMatch(b -> b.intersects(bCandidate))) {
					boxes2D.add(bCandidate.grow(0.05));
					
					Material material =
							sampler.doubleUniform() < 0.1 ?
									Material.LIGHT :
									sampler.doubleUniform() < 0.2 ?
											Material.mirror(0.75) :
											Material.matte(Color.oklch(0.8, 0.1, sampler.doubleUniform()));
											
					
					double h = sampler.doubleExponential(1);
					boxes.add(Box.$.pd(Vec3.zp(0, bCandidate.p()), Vec3.zp(h, bCandidate.d())).material(material));
					
					nTrials = 0;
				}
			}
		}
		
	}
	

	public Solid solid() {
		List<Solid> solids = new ArrayList<>(boxes.boxes);
		solids.add(HalfSpace.pn(Vec3.ZERO, Vec3.EZ, Material.matte(0.8)));
		
		return Group.of(solids);
	}
	
	
/*
	@Override
	public F1<Camera, Double> fCameraT() {
		ThinLens source = new ThinLens(1.0 / 3, 7.0, 0.1);
		Affine3 transformationStart = Affine3.IDENTITY.then(Affine3.translation(xyz(0, -7, 0)));
		
		return t -> 
				new TransformedCamera(
						source,
						transformationStart
								.then(Affine3.rotationAboutX(-(-Numeric.cosT(t) * 0.10 + 0.12)))
								.then(Affine3.rotationAboutZ(-t))
				);
	}
*/

	private static Affine3 camera(
			@ControlDoubleRange(p = -1.0, q = 1.0, scale = ControlDoubleRange.Scale.CYCLIC)
			double x,
			@ControlDoubleRange(p = 0.0, q = 1.0, scale = ControlDoubleRange.Scale.CYCLIC)
			double y
	) {
		return Affine3.IDENTITY
				.then(Affine3.translation(xyz(0, -7, 0)))
				.then(Affine3.rotationAboutX(-x))
				.then(Affine3.rotationAboutZ(-y));
	}
	
	
	// ================================================================================================================

	
	static void main() { App.run(); }
//	static void main() { Benchmark.run(); }
//	static void main() { Render.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(PathTracer.class,
										e(CityOfNight.class,
												e(Boxes.class
														, e(50)
														, e(Hash.class, e(0xE425CDF40718EA96L))
												),
												e(TransformedCamera.class,
														e(ThinLens.class, e(1.0 / 3), e(7.0), e(0.1)),
														e(CityOfNight::camera,
																e(0.12), e(-0.1)
														)
												)
										)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(1, 720, 720)),
								e(true),								
								e(false),								
								e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
						),
						e(ToneMapping2.class,
								e(AutoSoft.class, e(0x1p-4), e(1.0), e(true), e(1.0))
						)
				);
	}
	
	
	public static ElementF<Animation> setupRender() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFixed.constructor(1024)),
								e(PathTracerIterative.class,
										e(CityOfNight.class,
												e(Boxes.class
														, e(50)
														, e(Hash.class, e(0xE425CDF40718EA96L))
												),
												e(TransformedCamera.class,
														e(ThinLens.class, e(1.0 / 3), e(7.0), e(0.1)),
														e((x, y) -> Affine3.IDENTITY
																.then(Affine3.translation(Vec3.xyz(0, -7, 0)))
																.then(Affine3.rotationAboutX(-x))
																.then(Affine3.rotationAboutZ(-y)),
																e(0.12), e(-0.1)
														)
												)										),
										e(16)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(96, 720, 720)),
								e(true),								
								e(true),								
								e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
						),
						e(ToneMapping2.class,
								e(AutoSoft.class, e(0x1p-4), e(1.0))
						)
				);
	}
	

	// 2.81  0.14  2.76  3.35 16.00  (Iterative, Liberica 27) 
	// 2.63  0.09  2.56  2.92 16.00  (Iterative, GraalVM 25.0) 
	// 2.65  0.07  2.59  2.86 16.00  (Iterative, GraalVM 25.6)
	// 2.74  0.11  2.67  3.10 16.00  (Recursive, GraalVM 25.6)
	// 2.11  0.09  2.02  2.31 16.00  (RecursiveRR, GraalVM 25.6)
	public static ElementF<Animation> setupBenchmark() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFixed.constructor(16)),
								e(PathTracerRussianRoulette.class,
										e(CityOfNight.class,
												e(Boxes.class
														, e(50)
														, e(Hash.class, e(0xE425CDF40718EA96L))
												),
												e(TransformedCamera.class,
														e(ThinLens.class, e(1.0 / 3), e(7.0), e(0.1)),
														e((x, y) -> Affine3.IDENTITY
																.then(Affine3.translation(Vec3.xyz(0, -7, 0)))
																.then(Affine3.rotationAboutX(-x))
																.then(Affine3.rotationAboutZ(-y)),
																e(0.12), e(-0.1)
														)
												)
										)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(1, 640, 640)),
								e(true),								
								e(false),								
								e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
						),
						e(ToneMapping2.class,
								e(AutoSoft.class, e(0x1p-4), e(1.0), e(true), e(1.0))
						)
				);

	}
	
}
