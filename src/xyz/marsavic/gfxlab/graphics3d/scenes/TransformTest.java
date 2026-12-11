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
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import java.util.Collection;
import java.util.List;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


public record TransformTest(
		@ControlDoubleRange(p = 0, q = 1, scale = ControlDoubleRange.Scale.CYCLIC)
		double phiY,
		@ControlDoubleRange(p = 0, q = 1, scale = ControlDoubleRange.Scale.CYCLIC)
		double phiX,
		Camera camera
) implements FFSceneT {

	@Override
	public Solid solid() {
		var materialUVWalls = Grid.standardQuarter(Color.WHITE);
		var materialUVWallsL = Grid.standardQuarter(Color.hsb(0.00, 0.5, 0.8));
		var materialUVWallsR = Grid.standardQuarter(Color.hsb(0.33, 0.5, 0.8));
		
		return Group.of(
				HalfSpace.pn(Vec3.xyz(-1, 0,  0), Vec3.xyz( 1,  0,  0), materialUVWallsL),
				HalfSpace.pn(Vec3.xyz( 1, 0,  0), Vec3.xyz(-1,  0,  0), materialUVWallsR),
				HalfSpace.pn(Vec3.xyz( 0, 0, -1), Vec3.xyz( 0,  0,  1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 0,  1), Vec3.xyz( 0,  0, -1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 1,  0), Vec3.xyz( 0, -1,  0), materialUVWalls),
				
				Ball.cr(Vec3.xyz(0, 0.0, 0), 0.6, new Material(Phong.matte(Color.hsb(0.2, 0.8, 0.8)).specular(Color.WHITE).shininess(32)))
						.transformed(Affine3.chain(
								Affine3.scaling(Vec3.xyz(0.3, 1, 1)),
								Affine3.rotationAboutY(phiY),
								Affine3.rotationAboutX(phiX)
						))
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
										e(TransformTest.class,
												e(-0.2),
												e(0.1),
												e(TransformedCamera.class,
														e(Perspective.class, e(1 / 3.0)),
														e(Affine3.translation(xyz(0, -4, 0)))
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
