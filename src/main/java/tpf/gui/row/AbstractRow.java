// code by jph
package tpf.gui.row;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.TexturePaint;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import tpf.eng.mod.ScoreModel;
import tpf.gui.GlobalSwitch;
import tpf.plg.AbstractPlugin;
import tpf.plg.PanelGrid;

public abstract class AbstractRow implements MouseListener, MouseMotionListener, LazyMouseListener, MouseWheelListener, KeyListener {
  protected static final Color debugColor = new Color(128, 0, 128, 128);
  protected static final Color redlineColor = new Color(255, 0, 0, 128);
  protected static final Color towerMacroColor = new Color(255, 255, 38, 128);
  protected static final Color separatorLineColor = new Color(255, 255, 255, 64); // Colors.alpha064(Color.white);
  // ---
  public AbstractPlugin abstractPlugin; // final assigned when row is added to abstractFrame
  public ScoreModel scoreModel = null; // assigned when row is added to abstractFrame
  public JPanel jPanel = new JPanel(new BorderLayout()); // empty and transparent by default
  public int ticks_unit = 1; // prevent division by zero
  /** in rare cases myJComponent is assigned a different component, for instance a JProgressBar */
  public JComponent jComponent = new JComponent() {
    private int repaintCount = 0;

    @Override
    protected void paintComponent(Graphics _graphics) {
      Graphics2D graphics = (Graphics2D) _graphics;
      try {
        paintGraphics2D(graphics);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
      ++repaintCount;
      if (GlobalSwitch.debugFeaturesOn.isSelected()) {
        int sze = Math.min(getSize().height, 20);
        Rectangle myRectangle = abstractPlugin.jViewport_getViewRect();
        graphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, sze));
        graphics.setColor(debugColor);
        graphics.drawString("" + repaintCount, myRectangle.x, sze - 3);
      }
    }
  };

  protected Dimension jComponent_getSize() {
    return new Dimension(Math.max(jComponent.getSize().width, jComponent.getPreferredSize().width), //
        Math.max(jComponent.getSize().height, jComponent.getPreferredSize().height));
  }

  protected AbstractRow() {
    jPanel.setOpaque(false);
    new LazyMouse(this).addListenersTo(jComponent);
    jComponent.addMouseListener(this);
    jComponent.addMouseMotionListener(this);
    jComponent.addMouseWheelListener(this); //
    jComponent.addKeyListener(this);
    jComponent.setFocusable(true);
  }

  public int jComponent_getLocation_y = 0; // assigned in AbstractPlugin.initSizeBasedOnZoom, for in-window and offscreen rendering

  private void setBackgroundPaint(Graphics2D graphics) {
    BufferedImage bufferedImage = abstractPlugin.getBufferedImage();
    if (bufferedImage == null)
      graphics.setColor(Color.white);
    else {
      int width = bufferedImage.getWidth();
      int height = bufferedImage.getHeight();
      TexturePaint texturePaint = new TexturePaint(bufferedImage, //
          new Rectangle2D.Float(0, -jComponent_getLocation_y, width, height));
      graphics.setPaint(texturePaint);
    }
  }

  /** for on- and off-screen rendering
   * 
   * @param graphics */
  public final synchronized void paintGraphics2D(Graphics2D graphics) {
    ticks_unit = abstractPlugin.getTicks_unit();
    Dimension dimension = jComponent_getSize();
    setBackgroundPaint(graphics);
    graphics.fillRect(0, 0, dimension.width, dimension.height);
    if (GlobalSwitch.renderQualityLo.isSelected()) {
      // myGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
      // myGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
      // myGraphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_DEFAULT); // slow
    } else
      RenderQuality.setQuality(graphics);
    // ---
    render(graphics);
  }

  /** @param zoom is ranges between 0, 1, ... 4
   * @return */
  public abstract int getPreferredRowHeight(int zoom);

  /** render should not perform any structural heavy computations
   * 
   * implementation is not required, for instance {@link PanelGrid} delegates drawing to another JComponent
   * 
   * @param graphics */
  protected void render(Graphics2D graphics) {
    // empty for classes such as PanelGrid
  }

  @Override
  public final void mouseClicked(MouseEvent mouseEvent) {
    // this has to be empty!
  }

  @Override
  public final void mouseEntered(MouseEvent mouseEvent) {
    jComponent.requestFocusInWindow(); // does not invoke focusGained
    mouseEntered_protected(mouseEvent); // order of function calls is not particular yet
  }

  public void mouseEntered_protected(MouseEvent mouseEvent) {
    // empty by default
  }

  @Override
  public void mouseExited(MouseEvent mouseEvent) {
    // empty by default
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    // empty by default
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    // empty by default
  }

  @Override
  public void mouseDragged(MouseEvent mouseEvent) {
    // empty by default
  }

  @Override
  public void mouseMoved(MouseEvent mouseEvent) {
    // empty by default
  }

  // ---
  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    // empty by default
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    // empty by default
  }

  // ---
  @Override
  public void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
    // empty by default
  }

  // ---
  @Override
  public final void keyTyped(KeyEvent keyEvent) {
    // empty by default
  }

  @Override
  public void keyReleased(KeyEvent keyEvent) {
    // empty by default
  }

  @Override
  public void keyPressed(KeyEvent keyEvent) {
    // empty by default
  }

  public static JButton createSmallButton(Icon icon, String string) {
    JButton jButton = new JButton();
    jButton.setIcon(icon);
    jButton.setToolTipText(string);
    jButton.setBorderPainted(false);
    jButton.setOpaque(false);
    jButton.setFocusable(false);
    jButton.setPreferredSize(new Dimension(16, 16));
    return jButton;
  }
}
