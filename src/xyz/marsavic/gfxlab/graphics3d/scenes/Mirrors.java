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
import xyz.marsavic.graph.ControlInteger;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;


public record Mirrors(
	@ControlInteger(p = 0, q = 12, qIncluded = true)
	int nBalls,
	@ControlDoubleRange(p = 0.4, q = 0.001, scale = Scale.EXPONENTIAL, qIncluded = true)
	double k,
	double rx,
	double rz
) implements FFSceneT {
	
	@Override
	public Solid solid() {
		var materialUVWalls  = Grid.standardQuarter(Color.WHITE);
		var materialUVWallsL = Grid.standardQuarter(Color.hsb(0.00, 0.5, 1.0));
		var materialUVWallsR = Grid.standardQuarter(Color.hsb(0.33, 0.5, 1.0));
		
		Collection<Solid> solids = new ArrayList<>();
		Collections.addAll(solids,
				HalfSpace.pn(Vec3.xyz(-1, 0,  0), Vec3.xyz( 1,  0,  0), materialUVWallsL),
				HalfSpace.pn(Vec3.xyz( 1, 0,  0), Vec3.xyz(-1,  0,  0), materialUVWallsR),
				HalfSpace.pn(Vec3.xyz( 0, 0, -1), Vec3.xyz( 0,  0,  1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 0,  1), Vec3.xyz( 0,  0, -1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 1,  0), Vec3.xyz( 0, -1,  0), materialUVWalls)
		);
		
		for (int i = 0; i < nBalls; i++) {
			Vector c = Vector.polar(0.5, 1.0 * i / nBalls);
			Ball ball = Ball.cr(Vec3.yp(0, c), 0.4, uv -> Material.MIRROR);
			solids.add(ball);
		}
		
		return Group.of(solids);
	}
	
	
	@Override
	public Collection<Light> lights() {
		return List.of(
				Light.pc(Vec3.xyz(-0.8, -0.8, 0.8), Color.WHITE),
				Light.pc(Vec3.xyz(-0.8,  0.8, 0.8), Color.WHITE),
				Light.pc(Vec3.xyz( 0.8, -0.8, 0.8), Color.WHITE),
				Light.pc(Vec3.xyz( 0.8,  0.8, 0.8), Color.WHITE)
		);		
	}
	
	@Override
	public Camera camera() {
		return new TransformedCamera(
				new Perspective(k),
				Affine3.chain(
						Affine3.rotationAboutX(rx),
						Affine3.rotationAboutZ(rz),
						Affine3.translation(Vec3.xyz(0, -3, 0))
				)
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
									e(Mirrors.class
											, e(3)
											, e(0.4)
											, e(0.00965)
											, e(0.000765)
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
