// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.TexturePaint;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import ch.alpine.tensor.ext.ResourceData;

public class DecorativePanel {
  private static final BufferedImage BUFFERED_IMAGE = ResourceData.bufferedImage("/tpf/img/cover/decorative.jpg");

  /** @return JPanel with a decorative tiled background texture */
  public static JPanel create(LayoutManager layoutManager) {
    return new JPanel(layoutManager) {
      @Override
      protected void paintComponent(Graphics _g) {
        Dimension myDimension = getSize();
        if (BUFFERED_IMAGE != null) {
          Graphics2D graphics = (Graphics2D) _g.create();
          int width = BUFFERED_IMAGE.getWidth();
          int height = BUFFERED_IMAGE.getHeight();
          TexturePaint texturePaint = new TexturePaint(BUFFERED_IMAGE, //
              new Rectangle2D.Float(0, 0, width, height));
          graphics.setPaint(texturePaint);
          graphics.fillRect(0, 0, myDimension.width, myDimension.height);
          graphics.dispose();
        }
      }
    };
  }
}
