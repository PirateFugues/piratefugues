// code by jph
package tpf.gui.eng;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.awt.image.ImageObserver;

import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Stem;
import ch.alpine.sonata.Tone;
import tpf.gui.ColorUtil;

public final class RenderAttributes {
  public int zoom;
  public int ivory_unit;
  public int ivory_zero;
  public int ticks_unit;
  public int quarter;
  /** height of row, but also tweaked to encode dynamics baseline */
  public int height;
  public int stemHeight;
  public int slope_damping;
  public int segment;
  public NoteFlavor noteFlavor;
  public Color color;
  public Color colorDarker;
  public Color colorMeasure;
  // ---
  public int ticks;
  public Point2D point2D;
  public Note note;
  public int flags;
  /** tip of stem; away from notehead */
  public Point2D myPointTip;
  public Ornament ornament;
  public boolean ornament_canConvert;
  public Dynamic dynamics;
  public boolean dynamics_alignTop;
  public boolean dynamics_noHint;
  public Clef clef;
  public Stem stem;
  public KeySignature keySignature;
  // ---
  public ImageObserver imageObserver;

  public Color[] getColors() {
    return new Color[] { //
        // ---
        ColorUtil.withAlpha(color, 192), //
        ColorUtil.withAlpha(colorDarker, 160) };
  }

  public Point2D getNoteCenter(int ticks, Note note) {
    return new Point2D.Double( //
        (ticks + 0.5) * ticks_unit, //
        locationY(note.tone().ivory().ivory())); // + 0.5
  }

  public Point2D getNoteLeft(int ticks, Tone myTone) {
    return new Point2D.Double( //
        ticks * (double) ticks_unit, //
        locationY(myTone.ivory().ivory())); // + 0.5
  }

  public double locationY(double ivory) {
    return ivory_zero - ivory_unit * ivory;
  }

  // ---
  public double stemLineWidth() {
    return 1 + zoom / 3.0;
  }

  // ---
  public double measureLineWidth() {
    return measureLineWidth(zoom);
  }

  public static double measureLineWidth(int zoom) {
    return 1 + zoom / 5.0;
  }
}
