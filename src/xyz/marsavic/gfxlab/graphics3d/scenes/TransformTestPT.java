package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.FFSceneT;
import xyz.marsavic.gfxlab.graphics3d.Material;
import xyz.marsavic.gfxlab.graphics3d.Solid;
import xyz.marsavic.gfxlab.graphics3d.cameras.Perspective;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracerIterative;
import xyz.marsavic.gfxlab.graphics3d.solids.Ball;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.graphics3d.solids.Sky;
import xyz.marsavic.gfxlab.graphics3d.textures.Checkerboard;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


public record TransformTestPT(
		@ControlDoubleRange(p = 0, q = 1, scale = ControlDoubleRange.Scale.CYCLIC)
		double phiY,
		@ControlDoubleRange(p = 0, q = 1, scale = ControlDoubleRange.Scale.CYCLIC)
		double phiX,
		Camera camera
) implements FFSceneT {

	@Override
	public Solid solid() {
		return Group.of(
				Ball.cr(Vec3.xyz(0, 0.0, 0), 0.6,
//								new Material(Phong.matte(Color.hsb(0.15, 0.75, 0.5)).specular(Color.gray(0.05)).shininess(64))
								Material.glass()
						)
						.transformed(Affine3.IDENTITY
								.then(Affine3.scaling(Vec3.xyz(0.3, 1, 1)))
								.then(Affine3.rotationAboutY(phiY))
								.then(Affine3.rotationAboutX(phiX))
						),
				HalfSpace.pn(xyz(0, 0, -0.6), EZ, new Checkerboard(Vector.xy(1), Material.matte(0.50), Material.matte(0.35))),
				new Sky(Color.hsb(0.6, 0.7, 1.0), Color.hsb(0.6, 0.4, 1.0), xyz(-150, -380, 260), 0.04, Color.hsb(0.2, 0.1, 1.0))
		);
	}
	
	
	// ================================================================================================================
	
	
	static void main() { App.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(PathTracerIterative.class,
										e(TransformTestPT.class,
												e(-0.2),
												e(0.1),
												e(TransformedCamera.class,
														e(Perspective.class, e(1 / 3.0)),
														e(Affine3.translation(xyz(0, -4, 0)))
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
								e(AutoSoft.class, e(0x1p-4), e(1.0))
						)
				);
	}
	
}
