package xyz.marsavic.graph;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/** A spinner for an integer value between p and q; p can be greater than q. */
@Control(Vertex_Integer.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface ControlInteger {
	
	int p();
	int q();
	/** Whether q is a possible value. */
	boolean qIncluded() default false;
	
}
