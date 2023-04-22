// code by jph
package sys.col;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.function.BiFunction;

import javax.swing.JLabel;

import ch.alpine.tensor.img.Hue;

public class ImageConvert {
  private final BufferedImage bufferedImage;
  private final Dimension dimension;

  public ImageConvert(Image image) {
    bufferedImage = toType(image, BufferedImage.TYPE_INT_ARGB);
    dimension = new Dimension(bufferedImage.getWidth(), bufferedImage.getHeight());
  }

  public static BufferedImage toType(Image image, int type) {
    JLabel jLabel = new JLabel();
    Dimension dimension = new Dimension(image.getWidth(jLabel), image.getHeight(jLabel));
    BufferedImage myReturn = new BufferedImage(dimension.width, dimension.height, type); // BufferedImage.TYPE_BYTE_GRAY
    myReturn.createGraphics().drawImage(image, 0, 0, jLabel);
    return myReturn;
  }

  public BufferedImage toType(int type) {
    return toType(bufferedImage, type);
  }

  public final void apply(BiFunction<Point, Integer, Integer> biFunction) {
    for (int x = 0; x < dimension.width; ++x)
      for (int y = 0; y < dimension.height; ++y)
        bufferedImage.setRGB(x, y, biFunction.apply(new Point(x, y), bufferedImage.getRGB(x, y)));
  }

  public static BiFunction<Point, Integer, Integer> reduceIntensity(double factor) {
    return (p, rgba) -> {
      int rgb = rgba & 0xffffff;
      int a = (rgba >> 24) & 0xff;
      a = (int) Math.round(a * factor);
      return (a << 24) + rgb;
    };
  }

  public static BiFunction<Point, Integer, Integer> modifHSV(double s, double v) {
    return (p, rgba) -> {
      HueFromColor hueFromColor = HueFromColor.of(new Color(rgba, true));
      return Hue.of(hueFromColor.hue, hueFromColor.sat * s, hueFromColor.val * v, hueFromColor.alpha).getRGB();
    };
  }

  public static BiFunction<Point, Integer, Integer> makeWhiteTransparent(double mult) {
    return (p, rgba) -> {
      HueFromColor hueFromColor = HueFromColor.of(new Color(rgba, true));
      int rgb = rgba & 0xffffff;
      int a = (int) Math.min(Math.max(0, (1 + hueFromColor.sat - mult * hueFromColor.val) * 255), 255);
      return (a << 24) + rgb;
    };
  }

  public static BiFunction<Point, Integer, Integer> setTransparency(double alpha) {
    final int a = (int) Math.min(Math.max(0, alpha * 255), 255);
    return (p, rgba) -> {
      int rgb = rgba & 0xffffff;
      return (a << 24) + rgb;
    };
  }

  public static BufferedImage apply(Image image, BiFunction<Point, Integer, Integer> myBiFunction) {
    ImageConvert imageConvert = new ImageConvert(image);
    imageConvert.apply(myBiFunction);
    return imageConvert.toType(BufferedImage.TYPE_4BYTE_ABGR);
  }

  public static BufferedImage reduceIntensity(Image image, double factor) {
    return apply(image, reduceIntensity(factor));
  }

  public static BufferedImage modifHSV(Image image, double s, double v) {
    return apply(image, modifHSV(s, v));
  }

  public BufferedImage getBufferedImage() {
    return bufferedImage;
  }
}
