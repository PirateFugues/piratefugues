// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.TexturePaint;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

public class DecorativePanel {
  static BufferedImage bufferedImage = null;
  static {
    try {
      bufferedImage = ImageIO.read(new File("get/img/cover/decorative.jpg"));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  /** @return JPanel with a decorative tiled background texture */
  public static JPanel create(LayoutManager layoutManager) {
    return new JPanel(layoutManager) {
      @Override
      protected void paintComponent(Graphics graphics) {
        Dimension myDimension = getSize();
        if (bufferedImage != null) {
          Graphics2D myGraphics = (Graphics2D) graphics;
          int width = bufferedImage.getWidth();
          int height = bufferedImage.getHeight();
          TexturePaint texturePaint = new TexturePaint(bufferedImage, //
              new Rectangle2D.Float(0, 0, width, height));
          myGraphics.setPaint(texturePaint);
          myGraphics.fillRect(0, 0, myDimension.width, myDimension.height);
        }
      }
    };
  }
}
