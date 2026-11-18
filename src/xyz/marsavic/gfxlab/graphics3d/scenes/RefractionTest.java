package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.gfxlab.graphics3d.cameras.Perspective;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.RayTracerSimple;
import xyz.marsavic.gfxlab.graphics3d.solids.Ball;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.graphics3d.textures.Grid;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlDoubleRange.Scale;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import java.util.Collection;
import java.util.List;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


public record RefractionTest(
		@ControlDoubleRange(p = 0.25, q = 4, scale = Scale.EXPONENTIAL, qIncluded = true)
		double refractiveIndex1,
		@ControlDoubleRange(p = 0.25, q = 4, scale = Scale.EXPONENTIAL, qIncluded = true)
		double refractiveIndex2,
		Camera camera
) implements FFSceneT {
	
	@Override
	public Solid solid() {
		var materialUVWalls = Grid.standardQuarter(Color.WHITE);
		var materialUVWallsL = Grid.standardQuarter(Color.hsb(0.00, 0.5, 1.0));
		var materialUVWallsR = Grid.standardQuarter(Color.hsb(0.33, 0.5, 1.0));
		
		return Group.of(
				HalfSpace.pn(Vec3.xyz(-1, 0,  0), Vec3.xyz( 1,  0,  0), materialUVWallsL),
				HalfSpace.pn(Vec3.xyz( 1, 0,  0), Vec3.xyz(-1,  0,  0), materialUVWallsR),
				HalfSpace.pn(Vec3.xyz( 0, 0, -1), Vec3.xyz( 0,  0,  1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 0,  1), Vec3.xyz( 0,  0, -1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 1,  0), Vec3.xyz( 0, -1,  0), materialUVWalls),
				
				Ball.cr(Vec3.xyz(-0.3,  0.0,  0.3), 0.4, new Material(Phong.glass(Color.hsb(0.7, 0.2, 1.0)))),
				Ball.cr(Vec3.xyz( 0.4,  0.0, -0.4), 0.4, Material.GLASS),
				Ball.cr(Vec3.xyz(-0.3, -0.6, -0.4), 0.4, new Material(Phong.glass().refractiveIndex(refractiveIndex1))),
				Ball.cr(Vec3.xyz( 0.4,  0.6,  0.3), 0.4, new Material(Phong.glass().refractiveIndex(refractiveIndex2)))
		);
	}
	
	@Override
	public Collection<Light> lights() {
		return List.of(
				Light.pc(Vec3.xyz(-0.7, -0.7, 0.7), Color.WHITE),
				Light.pc(Vec3.xyz(-0.7,  0.7, 0.7), Color.WHITE),
				Light.pc(Vec3.xyz( 0.7, -0.7, 0.7), Color.WHITE),
				Light.pc(Vec3.xyz( 0.7,  0.7, 0.7), Color.WHITE)
		);
	}
	
	
	// ================================================================================================================

	
	static void main() { App.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(RayTracerSimple.class,
									e(RefractionTest.class
											, e(2.5)
											, e(0.6)
											, e(TransformedCamera.class
													, e(Perspective.class, e(1/3.0))
													, e(Affine3::isometryRT, e(0.0), e(0.0), e(0.0), e(0.0), e(-4.0), e(0.0))
											)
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
