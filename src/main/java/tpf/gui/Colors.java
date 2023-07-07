// code by jph
package tpf.gui;

import java.awt.Color;

import javax.swing.JButton;
import javax.swing.JProgressBar;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;

/** static functionality */
@ReflectionMarker
public class Colors {
  public static final Colors GLOBAL = LocalStatic.resourceLocator().tryLoad(new Colors());
  /** JToggleButton background when selected is 184 207 229
   * selection color subtracts 24 from each RGB value */
  public Color SELECTION = new Color(160, 183, 205);
  public Color SELECTION_BRIGHTER = new Color(182, 199, 216); // new Color(185, 212, 237); // new Color(175, 200, 224);
  //
  /** imitates color of {@link JProgressBar} text */
  public Color PROGRESS_BAR = new Color(99, 130, 191);
  /** background color of java native dialogs, e.g. JFileChooser
   * color can replace gradient paint of {@link JButton}s */
  public Color PANEL = new Color(238, 238, 238);
  /** approximation of color gold */
  public Color GOLD = new Color(224, 149, 4);
  public Color styleColor = new Color(16, 16, 16);
  public Color nogoColor = new Color(192 + 16, 96, 96);
  public Color quietColor = new Color(160, 160, 160); // either blackish or whiteish
  public Color insertedHint = new Color(170, 212, 150);
  public Color measureHelperColor = new Color(140, 140, 140);
  public Color failHint = new Color(192, 32, 32);
  public Color nada_insertionColor = new Color(220, 240, 200);
  public Color approvedColor = new Color(0, 128, 0);
  public Color ratingShading = new Color(134, 196, 63);
  public Color positiveWeightColor = new Color(163, 184, 204);
  public Color negativeWeightColor = new Color(204, 163, 182);
  public Color statusColor = new Color(64, 192, 64);
  public Color emotionColor = new Color(192, 192, 128);
  public Color singleColor = new Color(192, 64, 64);
  // ---
  public Color stackShading = new Color(128, 0, 128, 64);
  public Color emptyColor = new Color(192, 192, 0, 192);
  public Color evalcurve = new Color(141, 28, 16, 192);

  public static Color alpha064(Color color) {
    return new Color(color.getRed(), color.getGreen(), color.getBlue(), 64);
  }

  public static Color alpha128(Color color) {
    return new Color(color.getRed(), color.getGreen(), color.getBlue(), 128);
  }

  public static Color alpha192(Color color) {
    return new Color(color.getRed(), color.getGreen(), color.getBlue(), 192);
  }

  public static Color withAlpha(Color color, int alpha) {
    return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
  }
}
