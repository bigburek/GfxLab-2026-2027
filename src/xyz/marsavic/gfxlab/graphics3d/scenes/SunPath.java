package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.functions.F1;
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
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms.AutoSoft;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;
import xyz.marsavic.utils.Numeric;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


/**
 * The sun crossing the sky during the animation, from the sunrise in the east (+x) to the sunset in the west, through
 * the south (-y), at most 60 degrees above the horizon. The lower the sun, the redder and weaker its light, and the
 * redder the sky at the horizon.
 */
public record SunPath() implements FFSceneT {
	
	@Override
	public F1<Solid, Double> fSolidT() {
		Material red = new Material(Phong.matte(Color.hsb(0.0, 0.7, 0.8)).specular(Color.gray(0.15)).shininess(32));
		Material blue = new Material(Phong.matte(Color.hsb(0.6, 0.6, 0.8)));
		Material white = Material.matte(0.8);
		Solid objects = Group.of(
				HalfSpace.pn(ZERO, EZ, new Checkerboard(Vector.xy(1), Material.matte(0.75), Material.matte(0.5))),
				Ball.cr(xyz(-1.2, 4, 0.7), 0.7, red),
				Box.$.pd(xyz(0.8, 3.6, 0), EXYZ.mul(1.2)).material(blue),
				Cylinder.pdr(xyz(0, 6, 0), EZ, 0.4, white)
		);
		
		return t -> {
			double elevation = Numeric.sinT(t / 2) / 6;                  // In turns, at most 1/6 (60 degrees) at noon
			double azimuth = -t / 2;                                     // From +x through -y to -x
			Vec3 sun = xyz(
					Numeric.cosT(elevation) * Numeric.cosT(azimuth),
					Numeric.cosT(elevation) * Numeric.sinT(azimuth),
					Numeric.sinT(elevation)
			);
			double s = Numeric.sinT(elevation);                          // 0 at the horizon, about 0.87 at noon
			Color sunLight = Color.lerp(Color.rgb(1.0, 0.45, 0.2), Color.WHITE, Math.min(3 * s, 1)).mul(2 * Math.min(4 * s, 1));
			Color horizon  = Color.lerp(Color.rgb(1.0, 0.55, 0.3), Color.hsb(0.6, 0.3, 4.0), Math.min(4 * s, 1));
			Color zenith   = Color.hsb(0.6, 1.0, 1.2 * Math.min(4 * s + 0.1, 1));
			Sky sky = new Sky(zenith, horizon, sun, 0.04, sunLight);
			return Group.of(objects, sky);
		};
	}
	
	@Override
	public Camera camera() {
		return new TransformedCamera(new Perspective(0.5), Affine3.lookAt(xyz(0, 0.0, 1.0), xyz(0, 4.5, 1.0), EZ));
	}
	
	
	// ================================================================================================================
	
	
	static void main() { App.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(PathTracer.class,
										e(SunPath.class),
										e(8)
								),
								e(TransformationFromSize.ToGeometricFitT0_.class),
								e(xyz(60, 720, 480)),
								e(true),
								e(false),
								e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
						),
						e(ToneMapping2.class,
								e(AutoSoft.class, e(0x1p-4), e(1.0), e(false), e(0.85))
						)
				);
	}
	
}
