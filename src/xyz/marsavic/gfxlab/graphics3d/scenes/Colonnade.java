package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.Select;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.gfxlab.graphics3d.cameras.*;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracer;
import xyz.marsavic.gfxlab.graphics3d.solids.*;
import xyz.marsavic.gfxlab.graphics3d.textures.Checkerboard;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import java.util.ArrayList;
import java.util.List;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


/**
 * A test scene for cameras: two rows of columns on a checkerboard floor, with glossy balls at different distances
 * between them, lit by the sky and the sun (emissive solids, for the path tracer). The vertical lines show the
 * distortions of the projection, and the highlights the blur of the points out of focus.
 */
public record Colonnade(
		Camera camera
) implements FFSceneT {

	@Override
	public Solid solid() {
		List<Solid> solids = new ArrayList<>();
		solids.add(HalfSpace.pn(xyz(0, 0, 0), EZ,
				new Checkerboard(Vector.xy(1), Material.matte(0.5), Material.matte(0.4))));

		Material materialColumn = Material.matte(Color.hsb(0.1, 0.15, 0.5));
		for (int i = 0; i < 11; i++) {
			for (int side = -1; side <= 1; side += 2) {
				solids.add(Cylinder.pdr(xyz(3 * side, 4 * i, 0), EZ, 0.4, materialColumn));
			}
		}

		double[][] balls = {    // x, y, hue
				{-1.0,  4, 0.00},
				{ 1.1,  7, 0.12},
				{-0.6, 11, 0.55},
				{ 0.8, 16, 0.33},
				{-0.9, 23, 0.75},
		};
		for (double[] b : balls) {
			Phong phong = Phong.matte(Color.hsb(b[2], 0.75, 0.5)).specular(Color.gray(0.05)).shininess(64);
			solids.add(Ball.cr(xyz(b[0], b[1], 0.5), 0.5, new Material(phong)));
		}

		solids.add(new Sky(Color.hsb(0.6, 0.7, 1.0), Color.hsb(0.6, 0.4, 1.0), xyz(-150, -380, 260), 0.04, Color.hsb(0.2, 0.1, 1.0)));   // The sun behind the camera, outside the fisheye view
		return Group.of(solids);
	}


	// ================================================================================================================


	static void main() { App.run(); }


	/** The camera is chosen in the editor: perspective, orthographic, fisheye, thin lens, or Gaussian thin lens. */
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(PathTracer.class,
										e(Colonnade.class,
												e(TransformedCamera.class,
														e(Select::kth
																, e(0)
																, e(Perspective.class, e(0.4))
																, e(Orthographic.class, e(4.0))
																, e(FishEye.class, e(0.25))
																, e(ThinLens.class, e(0.4), e(9.35), e(0.15))
																, e(ThinLensGaussian.class, e(0.4), e(9.35), e(0.1))
														),
														e(Affine3::lookAt, e(xyz(1.0, -1.8, 4.0)), e(xyz(0, 10, 1.0)), e(EZ))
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
								e(AutoSoft.class, e(0.32), e(1.25), e(false), e(2.0))
						)
				);
	}

}
