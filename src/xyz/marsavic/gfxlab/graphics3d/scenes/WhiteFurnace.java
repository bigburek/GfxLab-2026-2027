package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFixed;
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
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ColorTransform;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.colortransforms.Multiply;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;

/**
 * The white furnace test: a white diffuse ball inside a uniformly bright sky. A surface that reflects all the light
 * (albedo 1) under uniform light has the same brightness as the sky, so the ball is invisible. A path tracer that loses
 * or adds energy, or a BSDF that does, shows the ball darker or brighter than the background.
 */
public record WhiteFurnace(
		Camera camera
) implements FFSceneT {
	
	@Override
	public Solid solid() {
		Ball sky = Ball.cr(ZERO, -1000.0, Material.LIGHT);
		Ball ball = Ball.cr(ZERO, 1.0, Material.MATTE);
		return Group.of(sky, ball);
	}
	
	// ================================================================================================================

	
	static void main() { App.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFixed.constructor(1)),
								e(PathTracerIterative.class,
										e(WhiteFurnace.class,
											e(TransformedCamera.class,
													e(Perspective.class, e(1.0 / 3)),
													e(Affine3.chain(
															Affine3.translation(Vec3.xyz(0, -4, 0))
													))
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
								e(ColorTransform::asColorTransformFromMatrixColor,
										e(Multiply.class, e(0.5))
								)
						)
				);
	}
	
}
