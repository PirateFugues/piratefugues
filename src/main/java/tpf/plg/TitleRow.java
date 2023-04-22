// code by jph
package tpf.plg;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;

import sys.gui.WindowAncestor;
import tpf.gui.row.AbstractRow;

public class TitleRow extends AbstractRow {
  public static final Color selectionRectColor = new Color(224, 224, 224, 128);
  public static final Color composerColor = new Color(96, 96, 96, 192);
  // ---
  final String string;

  public TitleRow(String string) {
    this(string, null);
  }

  public TitleRow(String string, String toolTipText) {
    this.string = string;
    jComponent.setToolTipText(toolTipText);
    WindowAncestor.movesBy(jComponent);
  }

  @Override
  protected void render(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    graphics.setColor(selectionRectColor);
    graphics.fill3DRect(0, 0, dimension.width, dimension.height, true);
    int baseline = dimension.height - 3;
    graphics.setFont(new Font(Font.DIALOG, Font.BOLD, dimension.height - 3 + abstractPlugin.abstractFrame.zoom));
    graphics.setColor(composerColor);
    // myGraphics.setColor(Colors.selection);
    // myGraphics.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
    graphics.drawString(string, 3, baseline);
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 14 + zoom;
  }
}
