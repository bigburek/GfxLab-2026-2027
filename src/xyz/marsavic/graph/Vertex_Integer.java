package xyz.marsavic.graph;

import javafx.geometry.Pos;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import xyz.marsavic.javafx.UtilsFX;
import xyz.marsavic.reactions.elements.Element;
import xyz.marsavic.reactions.elements.ElementValue;

import java.util.Collection;
import java.util.List;


public class Vertex_Integer extends HBox implements Vertex {
	
	public final ElementValue<Integer> element;
	
	public final VertexOutputJack vertexOutputJack;
	public final List<VertexOutputJack> outputJacks;
	
	
	public Vertex_Integer(ElementValue<Integer> element) {
		this(element, Integer.MIN_VALUE, Integer.MAX_VALUE);
	}
	
	public Vertex_Integer(ElementValue<Integer> element, ControlInteger control) {
		int p = control.p();
		int qLast = control.qIncluded() ? control.q() : control.q() + Integer.signum(p - control.q());
		this(element, Math.min(p, qLast), Math.max(p, qLast));
	}
	
	/** The vertex sets only values from min to max. */
	private Vertex_Integer(ElementValue<Integer> element, int min, int max) {
		this.element = element;
		
		getStyleClass().add("vertex");
		getStyleClass().add("vertex-integer");
		
		vertexOutputJack = new VertexOutputJack(element.out);
		
		int valueGiven = element.out.get();
		int value = Math.clamp(valueGiven, min, max);
		if (value != valueGiven) {
			element.setResult(value);
		}
		
		Spinner<Integer> spinner = new Spinner<>(min, max, value);
		
		// The spinner clamps a typed value only after it reports the value, so the value is clamped when it is parsed.
		UtilsFX.makeEditable(spinner, "-?\\d*", text -> Math.clamp(Integer.parseInt(text), min, max), Math.clamp(0, min, max), this::update);
		
		
		setAlignment(Pos.CENTER_LEFT);
		getChildren().addAll(
				spinner,
				vertexOutputJack
		);
		
		
		
		outputJacks = List.of(vertexOutputJack);
	}
	
	private void update(int newValue) {
		element.setResult(newValue);
	}
	
	
	@Override public Element element() { return element; }	
	@Override public Collection<VertexInputJack>  inputJacks () { return List.of(); }
	@Override public Collection<VertexOutputJack> outputJacks() { return outputJacks; }
	@Override public Region region() { return this; }
	
}
