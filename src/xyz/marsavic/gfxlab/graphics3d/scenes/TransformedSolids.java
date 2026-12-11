package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.gfxlab.graphics3d.cameras.Perspective;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.PathTracer;
import xyz.marsavic.gfxlab.graphics3d.solids.*;
import xyz.marsavic.gfxlab.graphics3d.textures.Checkerboard;
import xyz.marsavic.gfxlab.graphics3d.textures.ImageTexture;
import xyz.marsavic.gfxlab.graphics3d.textures.ImageTextureNearest;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.resources.Resources;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlDoubleRange.Scale;
import xyz.marsavic.javafx.UtilsFX;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


/**
 * Solids changed by affine transformations, on a floor: a ball scaled into an ellipsoid, a cube rotated about two
 * axes, a cube sheared into a parallelepiped, and a box with the texture F next to its mirror image, whose texture has
 * the reversed orientation. The parameter angle (in turns) rotates the ellipsoid and the cube about the vertical axis.
 */
public record TransformedSolids(
		@ControlDoubleRange(p = 0, q = 1, scale = Scale.CYCLIC)
		double angle
) implements FFSceneT {
	
	@Override
	public Solid solid() {
		Solid sky = Sky.clear(xyz(-350, -150, 300), 0.04);
		Solid floor = HalfSpace.pn(ZERO, EZ,
				new Checkerboard(Vector.xy(1), Material.matte(0.75), Material.matte(0.35)));
		ImageTexture f = new ImageTextureNearest(
				UtilsFX.matrixFromImage(Resources.class.getResourceAsStream("textures/F.png")));
		
		Solid ellipsoid = Ball.cr(ZERO, 1, glossy(0.0)).transformed(Affine3.chain(
				Affine3.scaling(xyz(0.8, 0.4, 0.4)),
				Affine3.rotationAboutZ(angle),
				Affine3.translation(xyz(-3.0, 6, 0.4))
		));
		Solid cube = Box.$.r(0.4).material(glossy(0.33)).transformed(Affine3.chain(
				Affine3.rotationAboutX(1.0 / 8),   // Standing on an edge
				Affine3.rotationAboutZ(angle),
				Affine3.translation(xyz(-1.4, 6, 0.4 * Math.sqrt(2)))
		));
		Solid parallelepiped = Box.$.r(0.4).material(glossy(0.6)).transformed(Affine3.chain(
				Affine3.unitVectors(EX, EY, xyz(0.5, 0, 1)),   // The shear: EZ maps to (0.5, 0, 1)
				Affine3.translation(xyz(0.1, 6, 0.4))
		));
		Solid box = Box.$.pq(xyz(-0.4, -0.1, 0), xyz(0.4, 0.1, 0.8)).material(f);
		Solid boxMoved = box.transformed(Affine3.translation(xyz(1.8, 6, 0)));
		Solid boxMirrored = box.transformed(Affine3.chain(
				Affine3.scaling(xyz(-1, 1, 1)),   // The mirror image about the yz plane
				Affine3.translation(xyz(2.9, 6, 0))
		));
		
		return Group.of(floor, ellipsoid, cube, parallelepiped, boxMoved, boxMirrored, sky);
	}
	
	private static Material glossy(double hue) {
		return new Material(Phong.matte(Color.hsb(hue, 0.7, 0.8)).specular(Color.gray(0.15)).shininess(32));
	}
	
	@Override
	public Camera camera() {
		return new TransformedCamera(new Perspective(0.4), Affine3.lookAt(xyz(0, 1, 2.8), xyz(0, 6, 0.3), EZ));
	}
	
	
	// ================================================================================================================
	
	
	static void main() { App.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(PathTracer.class,
										e(TransformedSolids.class, e(0.1)),
										e(16)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(1, 960, 480)),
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
