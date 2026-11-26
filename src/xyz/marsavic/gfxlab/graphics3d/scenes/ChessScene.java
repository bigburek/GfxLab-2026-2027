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
import xyz.marsavic.gfxlab.graphics3d.raytracers.RayTracerMaterial;
import xyz.marsavic.gfxlab.graphics3d.solids.Ball;
import xyz.marsavic.gfxlab.graphics3d.solids.Group;
import xyz.marsavic.gfxlab.graphics3d.solids.HalfSpace;
import xyz.marsavic.gfxlab.math.Affine3;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.gfxlab.tonemapping.ColorTransform;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping2;
import xyz.marsavic.gfxlab.tonemapping.ToneMapping3;
import xyz.marsavic.gfxlab.tonemapping.colortransforms.Identity;
import xyz.marsavic.reactions.elements.ElementF;
import xyz.marsavic.utils.Hash;

import java.util.ArrayList;
import java.util.List;

import static xyz.marsavic.gfxlab.math.Vec3.xyz;
import static xyz.marsavic.reactions.elements.Elements.e;


public record ChessScene(double cameraDistance, double cameraAngle) implements FFSceneT {

    private static final double FLOOR_Z = -3;
    private static final double TILE    = 4;

    @Override
    public Solid solid() {
        Material whitePiece = Material.matte(new Color(0.95,0.90,0.75));
        Material blackPiece = Material.matte(new Color(0.08,0.08,0.10));
        Material tileLight  = Material.matte(new Color(1,1,1));
        Material tileDark   = Material.matte(new Color(0.02,0.02,0.02));

        List<Solid> all = new ArrayList<>();

        all.add(HalfSpace.pn(xyz(0, 0, FLOOR_Z), xyz(0, 0, 1)).material(uv -> isLightTile(uv) ? tileLight : tileDark));

        double x = -2.2;
        double y = 0;
        double[][] bodyKing = { {0.6, 1.2}, {1.6, 0.9}, {2.5, 0.7}, {3.3, 0.8} };
        for (double[] s : bodyKing) {
            all.add(Ball.cr(xyz(x, y, FLOOR_Z + s[0]), s[1], uv -> whitePiece));
        }


        double xQueen = x + 5;
        double[][] bodyQueen = { {0.6, 1.1}, {1.5, 0.8}, {2.4, 0.6}, {3.2, 0.8} };
        for (double[] s : bodyQueen) {
            all.add(Ball.cr(xyz(xQueen, y, FLOOR_Z + s[0]), s[1], uv -> blackPiece));
        }

        int spikes = 8;

        for (int i = 0; i < spikes; i++) {
            double a = 2 * Math.PI * i / spikes;
            all.add(Ball.cr(
                    xyz(xQueen + 0.6 * Math.cos(a), y + 0.6 * Math.sin(a), FLOOR_Z + 3.9),
                    0.2,
                    uv -> blackPiece
            ));
        }
        all.add(Ball.cr(xyz(xQueen, y, FLOOR_Z + 4.3), 0.3, uv -> blackPiece));

        return Group.of(all.toArray(new Solid[0]));
    }

    private static boolean isLightTile(Vector uv) {
        int x = (int) Math.floor(uv.x() / TILE);
        int y = (int) Math.floor(uv.y() / TILE);
        return (x + y) % 2 == 0;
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

    @Override
    public Color colorBackground() {
        return Color.hsb(0.6, 0.4, 0.9);
    }

    static void main() { App.run(); }

    public static ElementF<Animation> setupApp() {
        return
                e(ToneMapping3.class,
                        new EAggregator(
                                e(AggregatorFrameLast::new),
                                e(RayTracerMaterial.class,
                                        e(ChessScene.class, e(-24), e(-0.3))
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