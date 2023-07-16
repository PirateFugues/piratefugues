package tpf.pag;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Objects;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.RenderQuality;

class SoloistComponent extends JComponent {
  private static final int GRID = 48;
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
//    drawLabel(graphics);
    
  }
  
  public void drawLabel(Graphics _g) {
    Graphics2D graphics = (Graphics2D) _g;
    graphics.setColor(new Color(128,128,128,128));
    graphics.fillRect(0, 0, 100, 100);
    graphics.setColor(Color.BLACK);
//    graphics.setFont(new Font(Font.DIALOG,));
//    graphics.drawString(">", count_repaint, count_repaint);
    int char_offset = 0x2100;
    RenderQuality.setQuality(graphics);
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, GRID / 2));
    for (int x = 0; x < 16; ++x)
      graphics.drawString(String.format("%x", x), GRID + x * GRID, GRID);
    for (int y = 0; y < 16; ++y)
      graphics.drawString(String.format("%x", y), 0, 2 * GRID + y * GRID);
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, GRID));
    for (int y = 0; y < 16; ++y)
      for (int x = 0; x < 16; ++x) {
        String string = new String(new int[] { char_offset + y * 16 + x }, 0, 1);
        graphics.drawString(string, GRID + x * GRID, 2 * GRID + y * GRID);
      }

  }

  public void set(PagesContainer pagesContainer) {
    this.pagesContainer = pagesContainer;
    repaint();
  }
}
