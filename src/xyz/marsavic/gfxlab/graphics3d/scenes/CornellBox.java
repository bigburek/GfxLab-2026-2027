package xyz.marsavic.gfxlab.graphics3d.scenes;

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
import xyz.marsavic.gfxlab.graphics3d.solids.Box;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlDoubleRange.Scale;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;
import xyz.marsavic.utils.Numeric;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


/**
 * The Cornell box: the room [-1, 1]^3 with a red left wall, a green right wall, a square area light on the ceiling,
 * a matte ball and a glass ball. The front side of the room is open.
 * <p>
 * The light is a thin box with the side lightSize, lightSize / 30 below the ceiling, so its shape does not depend on its
 * size. Its emittance is (0.6 / lightSize)^2, so it emits the same power for every size. A smaller light gives sharper
 * shadows, and more noise, since fewer paths hit it.
 */
public record CornellBox(
		Camera camera,
		@ControlDoubleRange(p = 0.02, q = 1.8, scale = Scale.EXPONENTIAL, qIncluded = true)
		double lightSize
) implements FFSceneT {

	@Override
	public Solid solid() {
		Material white = Material.matte(0.75);
		double h = lightSize / 2;
		return Group.of(
				HalfSpace.pn(xyz(-1, 0,  0), EX, Material.matte(Color.rgb(0.75, 0.15, 0.12))),
				HalfSpace.pn(xyz( 1, 0,  0), EX.inverse(), Material.matte(Color.rgb(0.15, 0.6, 0.15))),
				HalfSpace.pn(xyz( 0, 0, -1), EZ, white),
				HalfSpace.pn(xyz( 0, 0,  1), EZ.inverse(), white),
				HalfSpace.pn(xyz( 0, 1,  0), EY.inverse(), white),
				Box.$.pq(xyz(-h, -h, 1 - lightSize / 30), xyz(h, h, 1.01))
						.material(Material.light(Numeric.sqr(0.6 / lightSize))),
				Ball.cr(xyz(-0.42,  0.3,  -0.6 ), 0.4 , white),
				Ball.cr(xyz( 0.45, -0.25, -0.65), 0.35, Material.GLASS)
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
										e(CornellBox.class,
												e(TransformedCamera.class,
														e(Perspective.class, e(1 / 2.6)),
														e(Affine3.translation(xyz(0, -3.6, 0)))
												),
												e(0.6) // double lightSize
										),
										e(12)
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
