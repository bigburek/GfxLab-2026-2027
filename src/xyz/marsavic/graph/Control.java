package xyz.marsavic.graph;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * Marks an annotation as a control annotation. A control annotation on a constructor parameter selects the vertex of a
 * value connected to the input of that parameter. Without a control annotation, the type of the value selects the vertex.
 * <p>
 * The vertex class must have a public constructor with the parameters (ElementValue, the control annotation). The
 * vertex gives the meaning to the elements of the control annotation, and sets only the values they allow.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.ANNOTATION_TYPE)
public @interface Control {
	Class<? extends Vertex> value();
}
