package xyz.marsavic.gfxlab.tonemapping.colortransforms;

import xyz.marsavic.gfxlab.Color;
import xyz.marsavic.gfxlab.math.Vec3;
import xyz.marsavic.graph.ControlDoubleRange;
import xyz.marsavic.graph.ControlDoubleRange.Scale;
import xyz.marsavic.reactions.elements.Immutable;
import xyz.marsavic.gfxlab.tonemapping.ColorTransform;


@Immutable
public record HueShift(
		@ControlDoubleRange(p = 0, q = 1, scale = Scale.CYCLIC) double hueShift
) implements ColorTransform {
	
	@Override
	public Color at(Color color) {
		Vec3 hsb = color.hsb();
		return Color.hsb(hsb.add(Vec3.xyz(hueShift, 0, 0)));
	}
	
}
