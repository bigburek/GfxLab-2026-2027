package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.AggregatorOnDemand;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.*;
import xyz.marsavic.gfxlab.graphics3d.cameras.Perspective;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.RayTracerMaterial;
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
import java.util.random.RandomGenerator;

import static xyz.marsavic.gfxlab.math.Vec3.*;
import static xyz.marsavic.reactions.elements.Elements.*;

//import xyz.marsavic.gfxlab.graphics3d.raytracers.RayTracerSimple;


public record DiscoRoom(
	@ControlInteger(p = 0, q = 64)
	int nBalls,
	@ControlInteger(p = 0, q = 64)
	int nLights,
	Hash hash,
	@ControlDoubleRange(p = 0.1, q = 1000, scale = Scale.EXPONENTIAL)
	double shininess,
	Camera camera
) implements FFSceneT {
	
	
	@Override
	public Solid solid() {
		RandomGenerator rngBalls = hash.rng();
		
		var materialUVWalls = Grid.standardQuarter(Color.WHITE);
		
		Collection<Solid> solids = new ArrayList<>();
		Collections.addAll(solids,
				HalfSpace.pn(Vec3.xyz(-1, 0,  0), Vec3.xyz( 1,  0,  0), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 1, 0,  0), Vec3.xyz(-1,  0,  0), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 0, -1), Vec3.xyz( 0,  0,  1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 0,  1), Vec3.xyz( 0,  0, -1), materialUVWalls),
				HalfSpace.pn(Vec3.xyz( 0, 1,  0), Vec3.xyz( 0, -1,  0), materialUVWalls)
		);
		
		for (int i = 0; i < nBalls; i++) {
			double hue = rngBalls.nextDouble();
			Material material = rngBalls.nextDouble() < 0.8 ?
					new Material(Phong.matte(Color.oklch(1.0, 0.125, hue)).specular(Color.gray(0.11)).shininess(shininess)) :
					Material.MIRROR;
			
			solids.add(Ball.cr(Vec3.random(rngBalls).ZOtoMP(), 0.2, material));
		}
		
		return Group.of(solids);
	}
	
	
	@Override
	public Collection<Light> lights() {
		RandomGenerator rngLights = hash.add(0xE43B05F4302C4B1BL).rng();
		List<Light> lights = new ArrayList<>();
		for (int i = 0; i < nLights; i++) {
			lights.add(Light.pc(
					Vec3.random(rngLights).ZOtoMP(),
					Color.oklch(1.0, 0.125, rngLights.nextDouble()))
			);
		}
		return lights;
	}
	

	// ================================================================================================================
	

	static void main() { App.run(); }
	
	
	public static ElementF<Animation> setupApp() {
		return
				e(ToneMapping3.class,
						new EAggregator(
								e(AggregatorFrameLast::new),
								e(RayTracerSimple.class,
									e(DiscoRoom.class
											, e(16)
											, e(16)
											, e(Hash.class, e(0xF1A423D6167D9818L))
											, e(16.0)
											, e(TransformedCamera.class
												, e(Perspective.class
															, e(1.0/3)
												)
												, e(Affine3::isometryRT, e(0.0), e(0.0), e(0.0), e(0.0), e(-4.0), e(0.0))
											)
									)
									, e(16)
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
