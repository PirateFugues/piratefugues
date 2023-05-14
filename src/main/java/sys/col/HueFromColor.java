// code from Computer Graphics, by Donald Hearn and Pauline Baker
// adapted by jph
package sys.col;

import java.awt.Color;

import ch.alpine.tensor.img.Hue;

/** @see Hue */
public class HueFromColor {
  private static final double DIV_255 = 1.0 / 255;

  /** @param color
   * @return */
  public static HueFromColor of(Color color) {
    int r = color.getRed();
    int g = color.getGreen();
    int b = color.getBlue();
    int min = Math.min(r, Math.min(g, b));
    int max = Math.max(r, Math.max(g, b));
    double del = max - min;
    final double sat = max == 0 ? 0 : del / max;
    double hue;
    if (sat == 0) {
      hue = 0;
    } else {
      if (r == max) {
        int dif = g - b;
        hue = (dif < 0 ? 6 : 0) + dif / del;
      } else //
      if (g == max)
        hue = 2 + (b - r) / del;
      else
        // b == max
        hue = 4 + (r - g) / del;
      hue /= 6;
    }
    return new HueFromColor(hue, sat, max * DIV_255, color.getAlpha() * DIV_255);
  }

  // ---
  /** in [0,1] */
  public final double hue;
  /** in [0,1] */
  public final double sat;
  /** in [0,1] */
  public final double val;
  /** in [0,1] */
  public final double alpha;
  public final Color rgba;

  /** @param hue is periodically mapped to [0, 1)
   * @param sat in [0, 1]
   * @param val in [0, 1]
   * @param alpha in [0, 1] */
  private HueFromColor(double hue, double sat, double val, double alpha) {
    this.hue = hue;
    this.sat = sat;
    this.val = val;
    this.alpha = alpha;
    rgba = Hue.of(hue, sat, val, alpha);
  }

  @Override
  public String toString() {
    return "(" + hue + "," + sat + "," + val + "," + alpha + ")";
  }

  public String toFriendlyString() {
    return String.format("(%5.3f,%5.3f,%5.3f,%5.3f)", hue, sat, val, alpha);
  }
}
