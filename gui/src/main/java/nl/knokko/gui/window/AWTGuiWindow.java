package nl.knokko.gui.window;

import java.awt.*;
import java.awt.event.*;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Function;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.state.AWTComponentState;
import nl.knokko.gui.component.state.GuiComponentState;
import nl.knokko.gui.keycode.AWTConverter;
import nl.knokko.gui.keycode.KeyCode;
import nl.knokko.gui.mousecode.AWTMouseConverter;
import nl.knokko.gui.render.AWTGuiRenderer;
import nl.knokko.gui.texture.loader.AWTTextureLoader;
import nl.knokko.gui.texture.loader.GuiTextureLoader;
import nl.knokko.gui.util.CharBuilder;
import nl.knokko.gui.window.input.CharacterFilter;

public class AWTGuiWindow extends GuiWindow {
	
	public static float getMouseX(JFrame frame, int x){
		Insets insets = frame.getInsets();
		return (float) (x - insets.left) / (frame.getWidth() - 1 - insets.right - insets.left);
	}
	
	public static float getMouseY(JFrame frame, int y){
		Insets insets = frame.getInsets();
		return 1 - (float) (y - insets.top) / (frame.getHeight() - 1 - insets.top - insets.bottom);
	}
	
	private JFrame frame;

	/** When this window is embedded in another Swing UI instead of having its own frame, this is its panel. */
	private JPanel embeddedPanel;

	private Runnable stopHandler;

	/** The component that this window is rendered in: the embedded panel or the frame */
	private Component host() {
		return embeddedPanel != null ? embeddedPanel : frame;
	}

	private Insets insets() {
		return embeddedPanel != null ? new Insets(0, 0, 0, 0) : frame.getInsets();
	}

	public Component getHost() {
		return host();
	}

	public Insets getHostInsets() {
		return insets();
	}

	private float getMouseX(int x) {
		Insets insets = insets();
		return (float) (x - insets.left) / (host().getWidth() - 1 - insets.right - insets.left);
	}

	private float getMouseY(int y) {
		Insets insets = insets();
		return 1 - (float) (y - insets.top) / (host().getHeight() - 1 - insets.top - insets.bottom);
	}

	/**
	 * Opens this window inside another Swing UI instead of in a frame of its own. The caller must add the returned
	 * panel to its own layout and must call update() and render() regularly (for instance from a Swing timer).
	 * @param stopHandler called when a component of this window calls stopRunning()
	 */
	public JPanel openEmbedded(Runnable stopHandler) {
		this.stopHandler = stopHandler;
		embeddedPanel = guiRenderer.createPanel();
		embeddedPanel.setFocusable(true);
		embeddedPanel.setFocusTraversalKeysEnabled(false);
		Listener l = new Listener();
		embeddedPanel.addKeyListener(l);
		embeddedPanel.addMouseListener(l);
		embeddedPanel.addMouseWheelListener(l);
		embeddedPanel.addMouseMotionListener(l);
		embeddedPanel.addMouseListener(new MouseAdapter() {
			@Override public void mousePressed(MouseEvent e) { embeddedPanel.requestFocusInWindow(); }
		});
		state = createState();
		setMainComponentState();
		markChange();
		return embeddedPanel;
	}

	/** Gives the component that should replace the current one when the user tries to close the window, or null */
	public Function<GuiComponent, GuiComponent> getWindowCloseComponent() {
		return createCloseComponent;
	}

	@Override
	public void stopRunning() {
		super.stopRunning();
		if (stopHandler != null) stopHandler.run();
	}
	
	private final AWTTextureLoader textureLoader;
	private final AWTGuiRenderer guiRenderer;
	private final CharBuilder charBuilder;

	private Function<GuiComponent, GuiComponent> createCloseComponent;
	
	private int prevMouseX;
	private int prevMouseY;
	
	public AWTGuiWindow(){
		textureLoader = new AWTTextureLoader();
		guiRenderer = new AWTGuiRenderer(this);
		charBuilder = new CharBuilder(textureLoader);
	}

	@Override
	public void setWindowCloseComponent(Function<GuiComponent, GuiComponent> createCloseComponent) {
		this.createCloseComponent = createCloseComponent;
	}

	public JFrame getFrame(){
		return frame;
	}
	
	@Override
	protected void preUpdate() {}
	
	@Override
	protected void postUpdate(){
		Point mouse = host().getMousePosition();
		if (mouse != null) {
			if (prevMouseX != mouse.x || prevMouseY != mouse.y) {
				markChange();
			}
			prevMouseX = mouse.x;
			prevMouseY = mouse.y;
		} else {
			if (prevMouseX != -1 || prevMouseY != -1) {
				markChange();
			}
			prevMouseX = -1;
			prevMouseY = -1;
		}
	}
	
	private void invokeLater(Runnable action) {
		if (Thread.currentThread().getName().contains("AWT-EventQueue-")) {
			action.run();
		} else {
			SwingUtilities.invokeLater(action);
		}
	}
	
	@Override
	protected void directRender(){
		invokeLater(() -> {
			mainComponent.render(guiRenderer);
			guiRenderer.maybeRenderNow();
		});
	}
	
	@Override
	public void update() {
		invokeLater(super::update);
	}
	
	@Override
	public void setMainComponent(GuiComponent component) {
		invokeLater(() -> {
			super.setMainComponent(component);
		});
	}
	
	@Override
	protected void directClose(){
		invokeLater(() -> {
			frame.dispose();
		});
	}
	
	@Override
	protected void setMainComponentState() {
		invokeLater(super::setMainComponentState);
	}
	
	@Override
	protected void directOpen(String title, int width, int height, boolean border, BufferedImage iconImage) {
		invokeLater(() -> {
			frame = new JFrame();
			frame.add(guiRenderer.createPanel());
			frame.setUndecorated(!border);
			if (iconImage != null) {
				frame.setIconImage(iconImage);
			}
			frame.setSize(width, height);
			frame.setTitle(title);
			frame.setVisible(true);
			frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
			frame.setFocusTraversalKeysEnabled(false);
			Listener l = new Listener();
			frame.addKeyListener(l);
			frame.addMouseListener(l);
			frame.addMouseWheelListener(l);
			frame.addMouseMotionListener(l);
			frame.addWindowListener(l);
		});
	}
	
	@Override
	protected void directOpen(String title, boolean border, BufferedImage iconImage) {
		invokeLater(() -> {
			frame = new JFrame();
			frame.add(guiRenderer.createPanel());
			frame.setUndecorated(!border);
			frame.setExtendedState(Frame.MAXIMIZED_BOTH);
			if (iconImage != null) {
				frame.setIconImage(iconImage);
			}
			
			/* 
			 * When a user starts moving or resizing the window, it will resize to the 'size' of the window,
			 * which is being set by this method. Notice that the 'size' will be ignored until the user starts
			 * moving or resizing the window (it will stay fullscreen until then). 
			 * 
			 * To make moving and resizing a bit more pleasant, the 'size' will be set to the screen size divided by 2.
			 */
			Rectangle windowBounds = frame.getGraphicsConfiguration().getBounds();
			frame.setSize(windowBounds.width / 2, windowBounds.height / 2);
			
			frame.setTitle(title);
			frame.setVisible(true);
			frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
			frame.setFocusTraversalKeysEnabled(false);
			Listener l = new Listener();
			frame.addKeyListener(l);
			frame.addMouseListener(l);
			frame.addMouseWheelListener(l);
			frame.addMouseMotionListener(l);
			frame.addWindowListener(l);
		});
	}
	
	@Override
	protected GuiComponentState createState(){
		return new AWTComponentState(this);
	}
	
	@Override
	public void run(int fps){
		int frameTime = 1000000000 / fps;
		try {
			
			// First wait until the main component and frame have been set
			try {
				SwingUtilities.invokeAndWait(() -> {});
			} catch (InvocationTargetException e) {
				throw new RuntimeException(e);
			}
			
			// Then start running
			while(!shouldStopRunning && frame.isDisplayable()){
				long startTime = System.nanoTime();
				update();
				render();
				long sleepTime = startTime + frameTime - System.nanoTime();
				if(sleepTime > 0) {
					long millis = sleepTime / 1000000;
					Thread.sleep(millis, (int) (sleepTime - millis * 1000000));
				} //if sleepTime smaller than 0, we are behind schedule
			}
		} catch(InterruptedException ex){
			ex.printStackTrace();
		}
		close();
	}
	
	@Override
	public GuiTextureLoader getTextureLoader() {
		return textureLoader;
	}
	
	@Override
	public AWTGuiRenderer getRenderer() {
		return guiRenderer;
	}
	
	@Override
	public CharBuilder getCharBuilder() {
		return charBuilder;
	}
	
	@Override
	public float getMouseX() {
		Point mouse = host().getMousePosition();
		if(mouse == null)
			return Float.NaN;
		Insets insets = insets();
		return (float) (mouse.x - insets.left) / (host().getWidth() - 1 - insets.right - insets.left);
	}
	
	@Override
	public float getMouseY() {
		Point mouse = host().getMousePosition();
		if(mouse == null)
			return Float.NaN;
		Insets insets = insets();
		return 1 - (float) (mouse.y - insets.top) / (host().getHeight() - 1 - insets.top - insets.bottom);
	}
	
	@Override
	public float getMouseDX() {
		Point mouse = host().getMousePosition();
		Insets insets = insets();
		if (mouse != null && prevMouseX != -1)
			return (float) (mouse.x - prevMouseX) / (host().getWidth() - insets.right - insets.left);
		return 0;
	}
	
	@Override
	public float getMouseDY() {
		Point mouse = host().getMousePosition();
		Insets insets = insets();
		if (mouse != null && prevMouseY != -1)
			return (float) -(mouse.y - prevMouseY) / (host().getHeight() - insets.top - insets.bottom);
		return 0;
	}
	
	private class Listener implements KeyListener, MouseListener, MouseWheelListener, MouseMotionListener, WindowListener {

		public void mouseDragged(MouseEvent e) {}

		public void mouseMoved(MouseEvent e) {}

		public void mouseWheelMoved(MouseWheelEvent event) {
			//well... I will need magic numbers sometimes...
			float amount = event.getUnitsToScroll() * -0.01f;
			if(amount != 0){
				mainComponent.scroll(amount);
			}
		}

		public void mouseClicked(MouseEvent event) {
			/*
			 * Because even moving the mouse a little between pressing and
			 * releasing causes Swing to consider it a drag event rather than a
			 * click event, we use mouseReleased to handle clicks instead.
			 */
		}

		public void mousePressed(MouseEvent event) {
			input.setMouseDown(AWTMouseConverter.getMouseButton(event.getButton()));
		}

		public void mouseReleased(MouseEvent event) {
			float x = getMouseX(event.getX());
			float y = getMouseY(event.getY());
			int button = AWTMouseConverter.getMouseButton(event.getButton());
			if (input.isMouseButtonDown(button)) {
				mainComponent.click(x, y, button);
				input.setMouseUp(AWTMouseConverter.getMouseButton(event.getButton()));
			}
		}

		public void mouseEntered(MouseEvent e) {}

		public void mouseExited(MouseEvent e) {}

		public void keyTyped(KeyEvent event) {
			char c = event.getKeyChar();
			if(c != KeyEvent.CHAR_UNDEFINED && CharacterFilter.approve(c)){
				mainComponent.keyPressed(c);
			}
		}

		public void keyPressed(KeyEvent event) {
			int[] codes = AWTConverter.getDirect(event.getKeyCode());
			if (codes != null && codes[0] != KeyCode.UNDEFINED){
				for (int code : codes){
					mainComponent.keyPressed(code);
					input.setKeyDown(code);
				}
			}
		}

		public void keyReleased(KeyEvent event) {
			int[] codes = AWTConverter.getDirect(event.getKeyCode());
			if(codes != null && codes[0] != KeyCode.UNDEFINED){
				for(int code : codes){
					mainComponent.keyReleased(code);
					input.setKeyUp(code);
				}
			}
		}

		@Override
		public void windowOpened(WindowEvent e) {}

		@Override
		public void windowClosing(WindowEvent e) {
			if (createCloseComponent != null) {
				setMainComponent(createCloseComponent.apply(getMainComponent()));
			} else {
				stopRunning();
			}
		}

		@Override
		public void windowClosed(WindowEvent e) {
			System.out.println("The window was closed");
		}

		@Override
		public void windowIconified(WindowEvent e) {}

		@Override
		public void windowDeiconified(WindowEvent e) {}

		@Override
		public void windowActivated(WindowEvent e) {}

		@Override
		public void windowDeactivated(WindowEvent e) {}
	}

	@Override
	public int getPosX() {
		if (isOpen()) {
			return host().getLocationOnScreen().x + insets().left;
		} else {
			return -1;
		}
	}

	@Override
	public int getWidth() {
		if (isOpen()) {
			Insets insets = insets();
			return host().getWidth() - insets.left - insets.right;
		} else {
			return -1;
		}
	}

	@Override
	public int getPosY() {
		if (isOpen()) {
			return host().getLocationOnScreen().y + insets().top;
		} else {
			return -1;
		}
	}

	@Override
	public int getHeight() {
		if (isOpen()) {
			Insets insets = insets();
			return host().getHeight() - insets.top - insets.bottom;
		} else {
			return -1;
		}
	}
}
