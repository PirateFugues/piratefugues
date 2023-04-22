// code by jph
package tpf.gui.img;

import java.awt.image.BufferedImage;

import sys.col.ImageConvert;

public class StaffTerminator {
  public final static StaffTerminator default_instance = new StaffTerminator("none", new BufferedImage(185, 128, BufferedImage.TYPE_INT_ARGB));
  // ---
  final String string;
  final BufferedImage bufferedImage;

  public StaffTerminator(String string, BufferedImage bufferedImage) {
    this.string = string;
    this.bufferedImage = bufferedImage;
  }

  public BufferedImage getBufferedImage(double a) {
    return ImageConvert.reduceIntensity(bufferedImage, a);
  }

  @Override
  public String toString() {
    return string;
  }
}
