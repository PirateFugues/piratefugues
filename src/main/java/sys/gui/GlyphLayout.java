// code by jph
package sys.gui;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

// TODO TPF rename because name matches 2-3 other java/sun classes
public enum GlyphLayout {
  ;
  private static BufferedImage bufferedImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

  public static Rectangle2D getBounds(Font font, String string) {
    Graphics2D graphics = (Graphics2D) bufferedImage.getGraphics();
    FontRenderContext fontRenderContext = graphics.getFontRenderContext();
    TextLayout textLayout = new TextLayout(string, font, fontRenderContext);
    return textLayout.getBounds();
  }
}
