package xyz.marsavic.gfxlab;

import xyz.marsavic.functions.FB_O;
import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.arrays.Matrix;
import xyz.marsavic.gfxlab.arrays.MatrixColor;
import xyz.marsavic.gfxlab.arrays.MatrixInts;
import xyz.marsavic.resources.BorrowManagerMap;
import xyz.marsavic.time.Profiler;
import xyz.marsavic.utils.Parallel;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;


final public class UtilsGL {
	
	private UtilsGL() {}

	
	// ==================================================================================
	
	
	private static final Set<Profiler> profilers = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
	
	
	public static Profiler profiler(Object object, String description) {
		String name =
				String.format("%08x", System.identityHashCode(object)) +
						" " +
						object.getClass().getSimpleName() +
						" " +
						description;
		
		Profiler profiler = new Profiler(name);
		profilers.add(profiler);
		return profiler;
	}
	
	
	/**
	 * Live profilers, but not a live collection.
	 * The returned collection is immutable and contains only the profilers present at the moment of calling.
	 */
	public static Collection<Profiler> profilers() {
		synchronized (profilers) {
			return List.of(profilers.toArray(Profiler[]::new));
		}
	}
	
	public static Profiler profiler(FB_O<? super Profiler> filter, Comparator<? super Profiler> comparator) {
		return profilers.stream()
				.filter(filter::at).min(comparator)
				.orElseThrow();
	}
	
	
	// ==================================================================================
	
	
	public static final int parallelism;	
	
	static {
		// -Dparallelism=... sets it (e.g. all the processors on a server); by default 3/4 of the processors.
		int p = Integer.getInteger("parallelism", Runtime.getRuntime().availableProcessors() * 3 / 4);
//		int p = ForkJoinPool.getCommonPoolParallelism() + 1;
//		p = 1;
/*
		try {
			boolean obsRunning = false;
			obsRunning |= ProcessHandle.allProcesses().anyMatch(ph -> ph.info().command().orElse("").contains("obs64")); // Windows
			obsRunning |= !Utils.runCommand("top -b -n 1 | grep \" obs\"").isEmpty(); // Linux
			obsRunning |= true;
			if (obsRunning) {
				p -= 3;
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
*/
		parallelism = p;		
	}
	
	public static final Parallel parallel          = new Parallel(new ForkJoinPool(parallelism));
	public static final Parallel parallelReactions = new Parallel(new ForkJoinPool(parallelism));
	public static final Parallel parallelSampling  = new Parallel(new ForkJoinPool(parallelism)); // Only for adding samples, so that building frames does not wait for them.
	public static final Parallel parallelWaiting   = new Parallel(Executors.newVirtualThreadPerTaskExecutor()); // A virtual thread per task, for tasks that mostly wait for the other pools. Not for parallel loops, which would run in the common pool.
	
	
	// ==================================================================================

	

	public static final BorrowManagerMap<Matrix<Color>, Vector> matricesColor = new BorrowManagerMap<>(
			MatrixColor::new, (m, _sz) -> ((MatrixColor) m).fillBlack()
	);

	public static final BorrowManagerMap<Matrix<Integer>, Vector> matricesInt = new BorrowManagerMap<>(
			MatrixInts::new, (m, _sz) -> m.fill(0)
	);
	
}
