package xyz.marsavic.gfxlab.entry_points;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;
import xyz.marsavic.functions.A0;
import xyz.marsavic.geometry.Box;
import xyz.marsavic.geometry.Vector;
import xyz.marsavic.gfxlab.ElementAnimationSink;
import xyz.marsavic.gfxlab.resources.Resources;
import xyz.marsavic.graph.Graph;
import xyz.marsavic.graph.Vertex;
import xyz.marsavic.graph.VertexInputJack;
import xyz.marsavic.javafx.UtilsFX;
import xyz.marsavic.reactions.elements.Element;
import xyz.marsavic.reactions.elements.ElementValue;
import xyz.marsavic.utils.FileWatcher;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.stream.Stream;


public class App extends Application {

	static {
		System.setProperty("prism.forceGPU", "true");
//		System.setProperty("javafx.animation.fullspeed", "true");
//		System.setProperty("javafx.animation.pulse", "60");
//		System.setProperty("prism.vsync", "true");
//		System.setProperty("quantum.multithreaded", "false");
	}
	
	/** The class whose method setupApp gives the animation. */
	private static Class<?> setupClass;
	
	Stage primaryStage;
	Pane root;
	Graph graph;
	Region info;
	TextArea textArea;
	
	static final String cssFilePath = "resources/xyz/marsavic/gfxlab/resources/mars-dark2.css";
	
	
	AnimationTimer animationTimerProfiling = new AnimationTimer() {
		long timeLast = Long.MIN_VALUE;
		boolean firstTime = true;
		
		@Override
		public void handle(long timeNow) {
			long timePassed = timeNow - timeLast;
			if (!firstTime && timePassed < 1_000_000_000 / 15) {
				return;
			}
			firstTime = false;
			timeLast = timeNow;
			
			textArea.setText(Profiling.infoTextSystem() + Profiling.infoTextProfilers());
		}
	};
	
	
	
	/** Adds to the graph the element and the elements it depends on. input is the input the element is connected to, or null. */
	void addElements(Graph graph, Element e, Element.Input<?> input) {
		if (graph.map_element_vertex.containsKey(e)) {
			if (e instanceof ElementValue) {
				System.err.println(
						"The value " + e.name() + " is connected to several inputs. " +
						"Its vertex is not selected by the input " + input.name() + " of " + input.element().name() + "."
				);
			}
			return;
		}
		
		Vertex vertex = graph.createVertex(e, input);
		
		for (VertexInputJack inputJack : vertex.inputJacks()) {
			Element.Input<?> inputChild = inputJack.input;
			Element.Output<?> output = inputChild.output();
			addElements(graph, output.element(), inputChild);
			graph.createConnection(output, inputChild);
		}
	}
	
	
	void initGraph(Graph graph) {
		var sink = new ElementAnimationSink(Setups.invoke(setupClass, "setupApp"));		
		addElements(graph, sink, null);
	}
	
	
	@Override
	public void start(Stage primaryStage) {
		this.primaryStage = primaryStage;
		
		primaryStage.setTitle("GFX Lab - " + setupClass.getSimpleName());
		
		graph = new Graph();
		initGraph(graph);
		
		textArea = new TextArea();
		textArea.setEditable(false);
		info = textArea;
		
		root = new Pane(
				graph
		);
		
		graph   .prefWidthProperty ().bind(root.widthProperty ());
		graph   .prefHeightProperty().bind(root.heightProperty());
//		textArea.prefWidthProperty ().bind(root.widthProperty ());
//		textArea.prefHeightProperty().bind(root.heightProperty());
		textArea.setPrefWidth(900);
		textArea.setPrefHeight(250);
		
		info.layoutYProperty().bind(root.heightProperty().subtract(info.heightProperty()));
		
		textArea.setMouseTransparent(true);
		
		// A maximized window. Where the window manager does not maximize it (Sway, for a floating window), and after
		// it is restored, the window gets the size for the screen that contains it (see fitToScreen). JavaFX opens the
		// window on the primary screen, but the window manager can place it on another one (Sway: on the focused
		// output), so the size for the primary screen is only the first guess.
		Vector sceneSize = sceneSize(UtilsFX.getScreenBox());
		Scene scene = new Scene(root, sceneSize.x(), sceneSize.y());
		primaryStage.setMaximized(true);
		primaryStage.maximizedProperty().addListener((_, _, maximized) -> {
			if (!maximized) {
				Platform.runLater(this::fitToScreen);
			}
		});

//		Scene scene = new Scene(root, 1920, 1080);
		
		
		scene.getStylesheets().setAll(Resources.stylesheetURL);
		primaryStage.getIcons().setAll(Resources.iconsApplication());

		primaryStage.setFullScreenExitHint("");
		
		primaryStage.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
			A0 action = switch (event.getCode()) {
				case ESCAPE -> Platform::exit;
				case F1  -> () -> graph.makeLayout(Graph.layout1);
				case F2  -> () -> graph.makeLayout(Graph.layout2);
				case F3  -> () -> graph.makeLayout(Graph.layout3);
				case F8  -> System::gc;
				case F9  -> this::toggleInfo;
				case F11 -> () -> primaryStage.setFullScreen(!primaryStage.isFullScreen());
				default -> A0.NOOP;
			};
			
			action.at();
		});

		primaryStage.setScene(scene);
		primaryStage.show();
		
		Platform.runLater(() -> {
			graph.makeLayout(Graph.layout1);
			graph.centerOnZero();
		});
		
		animationTimerProfiling.start();
		
		try {
			//noinspection resource
			FileWatcher.watchFile(Paths.get(cssFilePath), this::reloadCSS);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	/** The window size for a screen: the larger of two sizes that fits it, or the whole screen if neither fits. */
	private static Vector sceneSize(Box screenBox) {
		Vector screenSize = screenBox.d();
		return Stream.of(Vector.xy(2400, 1200), Vector.xy(1840, 1000)).filter(screenSize::dominates).findFirst().orElse(screenSize);
	}
	
	
	/**
	 * Gives the window the size for the screen that contains its center, and centers it on that screen. The graph is
	 * centered again once the window has the new size.
	 */
	private void fitToScreen() {
		Stage stage = primaryStage;
		Scene scene = stage.getScene();
		double cx = stage.getX() + stage.getWidth() / 2, cy = stage.getY() + stage.getHeight() / 2;
		Screen screen = Screen.getScreensForRectangle(cx, cy, 1, 1).stream().findFirst().orElse(Screen.getPrimary());
		Box screenBox = UtilsFX.getScreenBox(screen);
		Vector d = sceneSize(screenBox);
		
		if (d.x() != scene.getWidth() || d.y() != scene.getHeight()) {
			graph.widthProperty().addListener(new ChangeListener<>() {
				@Override
				public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
					graph.widthProperty().removeListener(this);
					Platform.runLater(graph::centerOnZero);
				}
			});
			stage.setWidth (d.x() + stage.getWidth () - scene.getWidth ());    // The decorations keep their size.
			stage.setHeight(d.y() + stage.getHeight() - scene.getHeight());
		}
		stage.setX(screenBox.p().x() + (screenBox.d().x() - stage.getWidth ()) / 2);
		stage.setY(screenBox.p().y() + (screenBox.d().y() - stage.getHeight()) / 2);
	}
	
	
	private void reloadCSS() {
		Platform.runLater(() -> {
			primaryStage.getScene().getStylesheets().setAll("file:" + cssFilePath);
		});
	}
	
	private void toggleInfo() {
		UtilsFX.toggle(root, info);
	}
	
	
	private void makeLayout() {
		graph.makeLayout(Graph.layout1);
	}
	
	
	/** Shows the animation given by the method setupApp of the calling class. */
	public static void run() {
		run(Setups.STACK_WALKER.getCallerClass());
	}
	
	
	static void run(Class<?> c) {
		setupClass = c;
		launch(App.class);
	}
	
	
	/** Arguments: the fully qualified name of a class with the method setupApp. */
	public static void main(String[] args) throws ClassNotFoundException {
		run(Class.forName(new ParameterReader(args).next("class")));
	}
	
	
	@Override
	public void stop() {
	}	
	
}
