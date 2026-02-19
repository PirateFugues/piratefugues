// code by jph
package tpf.gui.eng;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.sonata.Divisions;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Stem;
import sys.mat.IntRange;

public abstract class AbstractBeam {
  protected static final double beamspace = 1.5;
  // ---
  final AbstractRender abstractRender;
  final RenderAttributes renderAttributes;
  private final NavigableMap<Integer, Integer> flagsMap = new TreeMap<>(); // determines how many flags are drawn
  private int stem_offset = 1;
  protected int stem_height = 1;

  protected AbstractBeam(AbstractRender abstractRender, RenderAttributes renderAttributes) {
    this.abstractRender = abstractRender;
    this.renderAttributes = renderAttributes;
    // ---
    int flags = 0;
    for (int myInt : Divisions.all(renderAttributes.quarter).get(0).getList())
      flagsMap.put(myInt - 1, flags++); // list only valid of entries if factors are 2,3 (!)
    // ---
    Stem stem = renderAttributes.stem;
    int ivory_unit = renderAttributes.ivory_unit;
    int stemHeight = renderAttributes.stemHeight;
    // ---
    switch (renderAttributes.noteFlavor) {
    case MODERN:
      stem_offset = 0 * ivory_unit * stem.signature();
      stem_height = stemHeight * ivory_unit * stem.signature();
      break;
    case MENSUR:
      stem_offset = 1 * ivory_unit * stem.signature();
      stem_height = stemHeight * ivory_unit * stem.signature();
      break;
    }
  }

  protected final int getFlags(int ticks) {
    return flagsMap.lowerEntry(ticks).getValue();
  }

  protected final double stemOffsetX(HeadType headType) {
    int pls = renderAttributes.stem.equals(Stem.UP) ? -1 : 0;
    Rectangle2D rectangle2D = abstractRender.getBounds(renderAttributes, headType); // myHeadBoundMap.get(myHeadType);
    switch (renderAttributes.noteFlavor) {
    case MODERN:
      double ofs = rectangle2D.getX() + rectangle2D.getWidth();
      return renderAttributes.stem.signature() * ofs + pls;
    case MENSUR:
    default:
      return pls;
    }
  }

  public final void drawSegment(Graphics2D graphics, int ticks, List<Note> list) {
    drawFlagBeamStem(graphics, ticks, list);
    drawDuration(graphics, ticks, list);
  }

  protected abstract void drawFlagBeamStem(Graphics2D graphics, int ticks, List<Note> list);

  protected abstract void drawDuration(Graphics2D graphics, int ticks, List<Note> list);

  /** fall-back for all single notes
   * 
   * @param graphics
   * @param ticks
   * @param note */
  protected final void drawFlagStem(Graphics2D graphics, int ticks, Note note) {
    double line_width = renderAttributes.stemLineWidth();
    int quarter = renderAttributes.quarter;
    // ---
    HeadType headType = HeadType.of(note.ticks(), quarter);
    Point2D point = renderAttributes.getNoteCenter(ticks, note);
    double cix_offset = stemOffsetX(headType);
    if (renderAttributes.stem.equals(Stem.UP))
      cix_offset -= (line_width - 1) / 2; // not sure if this formula is the best
    point.setLocation(point.getX() + cix_offset, point.getY());
    Point2D pointTip = new Point2D.Double(point.getX(), point.getY() - stem_height);
    Color[] paint_color = renderAttributes.getColors();
    graphics.setPaint(new GradientPaint(point, paint_color[0], pointTip, paint_color[1]));
    if (headType.hasStem) {
      Rectangle2D rectangle2D = new Rectangle2D.Double( //
          point.getX(), //
          Math.min(pointTip.getY(), point.getY() - stem_offset) + 1, //
          line_width, //
          Math.abs(point.getY() - stem_offset - pointTip.getY()));
      graphics.fill(rectangle2D);
    }
    // ---
    final int flags = getFlags(note.ticks());
    if (0 < flags) {
      renderAttributes.ticks = ticks;
      renderAttributes.note = note;
      renderAttributes.flags = flags;
      renderAttributes.myPointTip = pointTip;
      abstractRender.drawFlagStem(graphics, renderAttributes);
    }
  }

  public static void fillBeams(Graphics2D graphics, Path2D path2D, int flags, double unit) {
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(flags)) {
      graphics.fill(path2D);
      path2D.transform(new AffineTransform(1, 0, 0, 1, 0, beamspace * unit));
    }
  }

  final void drawDuration(Graphics2D graphics, int ticks, Note note) { // indicate note duration with box
    if (1 < note.ticks()) {
      int ivory_unit = renderAttributes.ivory_unit;
      int ticks_unit = renderAttributes.ticks_unit;
      graphics.setColor(renderAttributes.color);
      Point2D point = renderAttributes.getNoteCenter(ticks, note);
      graphics.draw3DRect( //
          (int) Math.round(point.getX() + ticks_unit * 0.66666666666), //
          (int) Math.round(point.getY() - ivory_unit * 0.5), //
          (int) Math.round((note.ticks() - 1.5) * ticks_unit), //
          ivory_unit - 1, true);
    }
  }
}
