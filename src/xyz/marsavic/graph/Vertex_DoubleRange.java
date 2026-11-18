package xyz.marsavic.graph;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import xyz.marsavic.gfxlab.UtilsGL;
import xyz.marsavic.graph.ControlDoubleRange.Scale;
import xyz.marsavic.reactions.elements.Element;
import xyz.marsavic.reactions.elements.ElementValue;

import java.util.Collection;
import java.util.List;


/** The vertex of a double value with the control {@link ControlDoubleRange}. */
public class Vertex_DoubleRange extends HBox implements Vertex {
	
	public final ElementValue<Double> element;
	
	public final VertexOutputJack vertexOutputJack;
	public final List<VertexOutputJack> outputJacks;
	
	private final double p, q;
	private final Scale scale;
	private final double min, max;   // The smallest and the largest possible value.
	private final String format;     // The format of the shown value.
	
	private volatile double value;
	
	
	public Vertex_DoubleRange(ElementValue<Double> element, ControlDoubleRange control) {
		this.element = element;
		p = control.p();
		q = control.q();
		scale = control.scale();
		
		if (scale == Scale.EXPONENTIAL && Math.signum(p) * Math.signum(q) <= 0) {
			throw new IllegalArgumentException("With the exponential scale, the interval between p and q must not contain 0: " + control);
		}
		
		double qLast = control.qIncluded() && scale != Scale.CYCLIC ? q : Math.nextAfter(q, p);
		min = Math.min(p, qLast);
		max = Math.max(p, qLast);
		
		// The text of the shown value always has 9 characters, so in a monospaced font its width and the position of
		// the decimal separator do not change. With the linear and the cyclic scale the text has 3 significant digits
		// of q - p in the plain notation, if the texts of p and q fit. Otherwise the text has 3 significant digits of
		// the value in the exponential notation, with a position for the sign.
		String plain = "%9." + (int) Math.clamp(2 - Math.floor(Math.log10(Math.abs(q - p))), 0, 8) + "f";
		boolean fits = scale != Scale.EXPONENTIAL && String.format(plain, p).length() == 9 && String.format(plain, q).length() == 9;
		format = fits ? plain : "% .2e";
		
		getStyleClass().add("vertex");
		getStyleClass().add("vertex-double-range");
		
		vertexOutputJack = new VertexOutputJack(element.out);
		
		double valueGiven = element.out.get();
		value = possible(valueGiven);
		if (value != valueGiven) {
			element.setResult(value);
		}
		
		Slider slider = new Slider(0, 1, position(value));
		if (scale == Scale.CYCLIC) {
			makeCyclic(slider);
		}
		
		Label label = new Label(text(value));
		
		slider.valueProperty().addListener((_, _, u) -> {
			value = possible(value(u.doubleValue()));
			label.setText(text(value));
			// The task reads the field, so the element gets the latest value in whatever order the tasks run.
			UtilsGL.parallelReactions.submit(() -> element.setResult(value));
		});
		
		
		setAlignment(Pos.CENTER_LEFT);
		getChildren().addAll(
				slider,
				label,
				vertexOutputJack
		);
		
		
		outputJacks = List.of(vertexOutputJack);
	}
	
	
	/** The value at the position u of the slider. The position is 0 at p and 1 at q. */
	private double value(double u) {
		return scale == Scale.EXPONENTIAL ? p * Math.pow(q / p, u) : p + u * (q - p);
	}
	
	/** The position of the slider at the value v. */
	private double position(double v) {
		return scale == Scale.EXPONENTIAL ? Math.log(v / p) / Math.log(q / p) : (v - p) / (q - p);
	}
	
	/**
	 * The possible value that replaces v. With the cyclic scale it differs from v by a multiple of q - p; otherwise
	 * it is the possible value closest to v.
	 */
	private double possible(double v) {
		if (scale == Scale.CYCLIC && (v < min || v > max)) {
			double u = position(v);
			v = value(u - Math.floor(u));
		}
		return Math.clamp(v, min, max);
	}
	
	private String text(double v) {
		return String.format(format, v);
	}
	
	
	/**
	 * Makes the position of the slider periodic in the pointer coordinate, with the track as one period: dragging
	 * past one end of the track continues from the other end.
	 */
	private static void makeCyclic(Slider slider) {
		double[] grab = { 0 };   // While the thumb is dragged: the position of the pointer minus the position of the slider.
		
		EventHandler<MouseEvent> handler = e -> {
			Node thumb = slider.lookup(".thumb");
			double w = thumb.getLayoutBounds().getWidth();
			double u = (e.getX() - w / 2) / (slider.getWidth() - w);
			if (e.getEventType() == MouseEvent.MOUSE_PRESSED) {
				grab[0] = e.getTarget() == thumb ? u - slider.getValue() : 0;
			}
			u -= grab[0];
			slider.setValue(u - Math.floor(u));
			e.consume();
		};
		
		slider.addEventFilter(MouseEvent.MOUSE_PRESSED, handler);
		slider.addEventFilter(MouseEvent.MOUSE_DRAGGED, handler);
	}
	
	
	@Override public Element element() { return element; }
	@Override public Collection<VertexInputJack>  inputJacks () { return List.of(); }
	@Override public Collection<VertexOutputJack> outputJacks() { return outputJacks; }
	@Override public Region region() { return this; }
	
}
