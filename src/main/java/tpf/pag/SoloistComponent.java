package tpf.pag;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Objects;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.RenderQuality;

class SoloistComponent extends JComponent {
  private PagesContainer pagesContainer = null;
  private int count_repaint = 0;

  @Override
  protected void paintComponent(Graphics graphics) {
    if (Objects.nonNull(pagesContainer))
      graphics.drawImage(pagesContainer.getImage(), 0, 0, null);
    ++count_repaint;
    RenderQuality.setQuality((Graphics2D) graphics);
    graphics.setColor(Color.GRAY);
    graphics.drawString("" + count_repaint, 0, 12);
  }

  public void set(PagesContainer pagesContainer) {
    this.pagesContainer = pagesContainer;
    repaint();
  }
}
