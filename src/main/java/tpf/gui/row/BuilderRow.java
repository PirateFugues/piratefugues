// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import tpf.gui.ColorUtil;

public abstract class BuilderRow extends TickedRow {
  @Override
  public final int getPreferredRowHeight(int zoom) {
    return 20 + zoom;
  }

  protected void showMessage(Graphics2D graphics, String string) {
    Dimension dimension = jComponent_getSize();
    Rectangle myViewRect = abstractPlugin.jViewport_getViewRect();
    graphics.setFont(new Font(Font.DIALOG, Font.BOLD, dimension.height - 8));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    int length = fontMetrics.stringWidth(string);
    graphics.setColor(ColorUtil.alpha064(new Color(255, 128, 0, 128))); // white
    Rectangle rectangle = new Rectangle(myViewRect.x, 0, length + 4, dimension.height);
    graphics.fill(rectangle);
    graphics.setColor(Color.GRAY);
    graphics.drawString(string, rectangle.x + 2, dimension.height - 5);
  }
}
