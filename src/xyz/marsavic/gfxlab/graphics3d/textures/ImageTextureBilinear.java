package xyz.marsavic.gfxlab.graphics3d.textures;

import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.arrays.MatrixColor;

public class ImageTextureBilinear extends ImageTexture {

    public ImageTextureBilinear(MatrixColor image) {
        super(image);
    }

    @Override
    protected Color colorAt(Vector p) {

        int x = (int)Math.floor(p.x()-0.5);
        int y = (int)Math.floor(p.y()-0.5);

        int w = image.width();
        int h = image.height();

        // wrap to 0 if at edge
        int x0 = Math.floorMod(x, w);
        int x1 = Math.floorMod(x + 1, w);
        int y0 = Math.floorMod(y, h);
        int y1 = Math.floorMod(y + 1, h);

        Color c00 = image.at(x0, y0);
        Color c10 = image.at(x1, y0);
        Color c01 = image.at(x0, y1);
        Color c11 = image.at(x1, y1);

        double fx = (p.x() - 0.5) - x;
        double fy = (p.y() - 0.5) - y;

        Color a = c00.mul(1.0 - fx).add(c10.mul(fx));
        Color b = c01.mul(1.0 - fx).add(c11.mul(fx));
        return a.mul(1.0 - fy).add(b.mul(fy));
    }
}
