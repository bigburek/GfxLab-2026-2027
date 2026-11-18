package xyz.marsavic.graph;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/** A double value between p and q, set by a slider that has p at its left end and q at its right end; p can be greater than q. */
@Control(Vertex_DoubleRange.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface ControlDoubleRange {
	
	double p();
	double q();
	Scale scale() default Scale.LINEAR;
	/** Whether q is a possible value. With the cyclic scale, q is never a possible value. */
	boolean qIncluded() default false;
	
	
	enum Scale {
		/** Equal distances along the slider change the value by equal differences. */
		LINEAR,
		/** Equal distances along the slider change the value by equal ratios. The interval between p and q must not contain 0. */
		EXPONENTIAL,
		/** The linear scale with the two ends of the slider joined: p and q represent the same value. */
		CYCLIC,
	}
	
}
