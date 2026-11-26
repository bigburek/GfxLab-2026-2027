package xyz.marsavic.gfxlab.graphics3d.scenes;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Animation;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.TransformationFromSize;
import xyz.marsavic.gfxlab.aggregation.AggregatorFrameLast;
import xyz.marsavic.gfxlab.aggregation.EAggregator;
import xyz.marsavic.gfxlab.arrays.MatrixColor;
import xyz.marsavic.gfxlab.entry_points.App;
import xyz.marsavic.gfxlab.graphics3d.Camera;
import xyz.marsavic.gfxlab.graphics3d.FFSceneT;
import xyz.marsavic.gfxlab.graphics3d.Material;
import xyz.marsavic.gfxlab.graphics3d.Solid;
import xyz.marsavic.gfxlab.graphics3d.cameras.Perspective;
import xyz.marsavic.gfxlab.graphics3d.cameras.TransformedCamera;
import xyz.marsavic.gfxlab.graphics3d.raytracers.RayTracerMaterial;
import xyz.marsavic.gfxlab.graphics3d.solids.Ball;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.graphics3d.textures.ImageTextureBilinear;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.resources.Resources;
import xyz.marsavic.gfxlab.tonemapping.ColorTransform;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.colortransforms.Identity;
import xyz.marsavic.javafx.UtilsFX;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;


import static xyz.marsavic.gfxlab.math.Vec3.xyz;
import static xyz.marsavic.reactions.elements.Elements.e;

public record SolarSystem(double cameraDistance, double cameraAngle) implements FFSceneT {

    @Override
    public Solid solid() {
        MatrixColor mercuryImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_mercury.jpg"));
        MatrixColor venusImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_venus_surface.jpg"));
        MatrixColor earthImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/earth.jpg"));
        MatrixColor marsImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_mars.jpg"));
        MatrixColor jupiterImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_jupiter.jpg"));
        MatrixColor saturnImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_saturn.jpg"));
        MatrixColor uranusImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_uranus.jpg"));
        MatrixColor neptuneImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_neptune.jpg"));
        MatrixColor sunImage = UtilsFX.matrixFromImage(
                Resources.class.getResourceAsStream("textures/2k_sun.jpg"));

// Textures
        ImageTextureBilinear mercuryTexture = new ImageTextureBilinear(mercuryImage);
        ImageTextureBilinear venusTexture = new ImageTextureBilinear(venusImage);
        ImageTextureBilinear earthTexture = new ImageTextureBilinear(earthImage);
        ImageTextureBilinear marsTexture = new ImageTextureBilinear(marsImage);
        ImageTextureBilinear jupiterTexture = new ImageTextureBilinear(jupiterImage);
        ImageTextureBilinear saturnTexture = new ImageTextureBilinear(saturnImage);
        ImageTextureBilinear uranusTexture = new ImageTextureBilinear(uranusImage);
        ImageTextureBilinear neptuneTexture = new ImageTextureBilinear(neptuneImage);
        ImageTextureBilinear sunTexture = new ImageTextureBilinear(sunImage);

        Ball sun = Ball.cr(
                xyz(0, 2, 0),
                4,
                uv -> sunTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball mercury = Ball.cr(
                orbit(7, 20),
                0.7,
                uv -> mercuryTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball venus = Ball.cr(
                orbit(10, 140),
                1.1,
                uv -> venusTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball planetEarth = Ball.cr(
                orbit(13.5, 220),
                1.2,
                uv -> earthTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball mars = Ball.cr(
                orbit(17, 300),
                0.9,
                uv -> marsTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball jupiter = Ball.cr(
                orbit(23, 190),
                3.0,
                uv -> jupiterTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball saturn = Ball.cr(
                orbit(30, 280),
                2.6,
                uv -> saturnTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball uranus = Ball.cr(
                orbit(36, 100),
                1.8,
                uv -> uranusTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );

        Ball neptune = Ball.cr(
                orbit(41, 345),
                1.7,
                uv -> neptuneTexture.at(Vector.xy(uv.x() - 2, (uv.y() + 1) / 2))
        );


        return Group.of(sun,mercury,venus,planetEarth,mars,jupiter,saturn,uranus,neptune);
    }

    @Override
    public Camera camera() {
        return new TransformedCamera(
                new Perspective(1 / 3.0),
                Affine3.chain(
                        Affine3.translation(Vec3.xyz(0, cameraDistance, 0)),
                        Affine3.rotationAboutX(cameraAngle * 0.25)
                )
        );
    }

    static Vec3 orbit(double r, double deg) {
        double a = Math.toRadians(deg);
        return new Vec3(r * Math.cos(a), 2 + r * Math.sin(a), 0);
    }

    static void main() { App.run(); }

    public static ElementF<Animation> setupApp() {
        return
                e(ToneMapping3.class,
                        new EAggregator(
                                e(AggregatorFrameLast::new),
                                e(RayTracerMaterial.class,
                                        e(SolarSystem.class, e(-50), e(0.0))
                                ),
                                e(TransformationFromSize.ToGeometricFitT0_.class),
                                e(xyz(1, 640, 640)),
                                e(true),
                                e(false),
                                e(Hash.class, e(0x8EE6B0C4E02CA7B2L))
                        ),
                        e(ToneMapping2.class,
                                e(ColorTransform::asColorTransformFromMatrixColor, e(Identity.class))
                        )
                );
    }
}
