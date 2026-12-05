package xyz.marsavic.gfxlab.tonemapping.colortransforms;

import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.reactions.elements.Immutable;
import xyz.marsavic.gfxlab.tonemapping.ColorTransform;


@Immutable
public record Multiply(
		@ControlDoubleRange(p = 1e-3, q = 1e3, scale = ControlDoubleRange.Scale.EXPONENTIAL)
		double factor
) implements ColorTransform {
	
	@Override
	public Color at(Color color) {
		return color.mul(factor);
	}
	
}
