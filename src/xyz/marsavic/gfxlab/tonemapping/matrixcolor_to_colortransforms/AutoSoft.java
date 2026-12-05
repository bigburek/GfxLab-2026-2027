package xyz.marsavic.gfxlab.tonemapping.matrixcolor_to_colortransforms;

import xyz.marsavic.functions.F1;
import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.arrays.Array2;
import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.UtilsGL;
import xyz.marsavic.gfxlab.tonemapping.ColorTransform;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlDoubleRange.*;


/**
 * Chooses a color transformation for an image: scales each color so that its luminance L becomes
 * 1 - 1 / (1 + (preFactor L)^power), which approaches 1 for bright colors. With autoPostFactor, the result is
 * then scaled so that the largest component in the image is 1.
 */
// TODO
public record AutoSoft(
	@ControlDoubleRange(p = 1e-4, q = 1e4, scale = Scale.EXPONENTIAL)
	double preFactor,

	@ControlDoubleRange(p = 1e-4, q = 1e4, scale = Scale.EXPONENTIAL)
	double power,

	boolean autoPostFactor,

	@ControlDoubleRange(p = 1e-4, q = 1e4, scale = Scale.EXPONENTIAL)
	double postFactor		
) implements F1<ColorTransform, Array2<Color>> {
	
	public AutoSoft(
			@ControlDoubleRange(p = 1e-4, q = 1e4, scale = Scale.EXPONENTIAL)
			double preFactor,
			
			@ControlDoubleRange(p = 1e-4, q = 1e4, scale = Scale.EXPONENTIAL)
			double power
	) {
		this(preFactor, power, true, 1);
	}
	
	
	private double lFactor(double lSrc) {
		double lPre = lSrc * preFactor;
		double lDst = 1 - 1 / (1 + Math.pow(lPre, power));
		
		double f = lDst / lSrc;
		if (Double.isNaN(f)) {
			f = 0;
		}
		return f;
	}
	
	
	/**
	 * The factor by which the colors are finally multiplied: postFactor, or, with autoPostFactor, the factor that makes
	 * the largest component in the image 1.
	 */
	public double postFactorFor(Array2<Color> colorArray2) {
		if (!autoPostFactor) {
			return postFactor;
		}
		
		Vector size = colorArray2.size();
		double[] maxY = new double[size.yInt()];
		
		UtilsGL.parallel.parallelY(size, y -> {
			maxY[y] = Double.NEGATIVE_INFINITY;
			for (int x = 0; x < size.xInt(); x++) {
				Color c = colorArray2.at(x, y);
				Color result = c.mul(lFactor(c.luminance()));
				maxY[y] = Math.max(maxY[y], result.max());
			}
		});
		
		// TODO Replace with fork-join task.
		
		double max = Double.NEGATIVE_INFINITY;
		for (int y = 0; y < size.yInt(); y++) {
			max = Math.max(max, maxY[y]);
		}
		
		return Math.nextDown(Math.nextDown(1.0)) / max; // Due to fp errors we can get final color components greater than 1, so we play it safe by lowering this factor slightly.
	}
	
	
	@Override
	public ColorTransform at(Array2<Color> colorArray2) {
		double postFactor_ = postFactorFor(colorArray2);
		return color -> color.mul(lFactor(color.luminance()) * postFactor_);
	}
	
}
