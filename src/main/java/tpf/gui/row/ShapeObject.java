// code by jph
package tpf.gui.row;

import java.awt.Rectangle;
import java.awt.Shape;

import tpf.eng.mus.ScoreEntry;

/** immutable */
public class ShapeObject implements Comparable<ShapeObject> {
  public static final ShapeObject dummy = new ShapeObject(ShapeType.PLAY_START, null, new ScoreEntry(0, 0), new Rectangle());
  // ---
  public final ShapeType shapeType;
  public final Object object;
  public final ScoreEntry scoreEntry;
  public final Shape shape;

  public ShapeObject(ShapeType shapeType, Object object, ScoreEntry scoreEntry, Shape shape) {
    this.shapeType = shapeType;
    this.object = object;
    this.scoreEntry = scoreEntry;
    this.shape = shape;
    // ---
    if (shapeType == null || scoreEntry == null || shape == null)
      new RuntimeException("ShapeObject cannot host null coordinates").printStackTrace();
  }

  public int getTicks() {
    return scoreEntry.ticks();
  }

  @Override
  public int compareTo(ShapeObject shapeObject) {
    int cmp = Integer.compare(shapeType.ordinal(), shapeObject.shapeType.ordinal());
    return cmp != 0 ? cmp : shapeObject.scoreEntry.compareTo(scoreEntry);
  }
}
