// code by jph
package sys.col;

import java.awt.Color;
import java.util.Iterator;
import java.util.stream.IntStream;

import ch.alpine.tensor.img.ColorDataIndexed;
import ch.alpine.tensor.img.ColorDataLists;
import ch.alpine.tensor.img.Hue;

/** taken from stackoverflow
 * 
 * Perceived brightness? Luminance?
 * (standard for certain color spaces): (0.2126*R + 0.7152*G + 0.0722*B)
 * (perceived option 1): (0.299*R + 0.587*G + 0.114*B)
 * (perceived option 2, slower to calculate): sqrt( 0.241*R^2 + 0.691*G^2 + 0.068*B^2 ) ? sqrt( 0.299*R^2 + 0.587*G^2 + 0.114*B^2 )
 * 
 * I think what you are looking for is the RGB -> Luma conversion formula.
 * 
 * Photometric/digital ITU-R:
 * Y = 0.2126 R + 0.7152 G + 0.0722 B
 * 
 * Digital CCIR601 (gives more weight to the R and B components):
 * Y = 0.299 R + 0.587 G + 0.114 B
 * 
 * If you are willing to trade accuracy for performance, there are two approximation formulas for this one:
 * Y = 0.33 R + 0.5 G + 0.16 B
 * Y = 0.375 R + 0.5 G + 0.125 B
 * 
 * These can be calculated quickly as
 * Y = (R+R+B+G+G+G)/6
 * Y = (R+R+R+B+G+G+G+G)>>3 */
public class HuePalette implements Iterable<Color> {
  // { 0.30, 0.59, 0.11 };
  // { 0.40, 0.55, 0.25 };
  // { 0.45, 0.50, 0.35 };
  private static final double[] WEIGHTS = new double[] { 0.45, 0.50, 0.4 };
  /** luma */
  public static final HuePalette LUMA = HuePalette.of(ColorDataLists._250.cyclic());

  public static HuePalette of(ColorDataIndexed colorDataIndexed) {
    return new HuePalette(colorDataIndexed, WEIGHTS);
  }

  // ---
  private final ColorDataIndexed colorDataIndexed;
  private final double[] hue;
  private final double[] value;
  private final double min;

  private HuePalette(ColorDataIndexed colorDataIndexed, double[] weights) {
    this.colorDataIndexed = colorDataIndexed;
    // ---
    hue = new double[length()];
    value = new double[length()];
    int index = 0;
    double min = 1e7;
    for (Color color : this) {
      hue[index] = HueFromColor.of(color).hue;
      value[index] = fakeITU(weights, color);
      min = Math.min(min, value[index]);
      ++index;
    }
    this.min = min;
  }

  private static double fakeITU(double[] weights, Color color) {
    int r = color.getRed();
    int g = color.getGreen();
    int b = color.getBlue();
    int r2 = r * r;
    int g2 = g * g;
    int b2 = b * b;
    return Math.sqrt(weights[0] * r2 + weights[1] * g2 + weights[2] * b2) / Math.sqrt(r2 + g2 + b2);
  }

  public Color getColor(int index) {
    return colorDataIndexed.getColor(index);
  }

  public Color getColor(int index, double sat, double val, double alpha) {
    int mod = Math.floorMod(index, length());
    return Hue.of(hue[mod], sat, val * Math.pow(min / value[mod], sat), alpha);
  }

  public int length() {
    return colorDataIndexed.length();
  }

  @Override
  public Iterator<Color> iterator() {
    return IntStream.range(0, colorDataIndexed.length()) //
        .mapToObj(colorDataIndexed::getColor) //
        .iterator();
  }

  public void printTable() {
    for (Color color : this)
      System.out.println(String.format("%d,%d,%d,%d", color.getRed(), color.getGreen(), color.getBlue(), 255));
  }
}
