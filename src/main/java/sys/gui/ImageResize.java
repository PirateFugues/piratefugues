// code by jph
package sys.gui;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

import ch.alpine.bridge.awt.RenderQuality;

public class ImageResize {
  public static BufferedImage from(Image image, int width, int height) {
    BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = bufferedImage.createGraphics();
    graphics.setComposite(AlphaComposite.Src);
    RenderQuality.setQuality(graphics);
    graphics.drawImage(image, 0, 0, width, height, null);
    return bufferedImage;
  }
}
