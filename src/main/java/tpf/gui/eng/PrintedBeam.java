// code by jph
package tpf.gui.eng;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

import tpf.eng.Note;
import tpf.eng.mus.Stem;
import tpf.gui.GlobalSwitch;

abstract class PrintedBeam extends AbstractBeam {
  protected PrintedBeam(AbstractRender abstractRender, RenderAttributes renderAttributes) {
    super(abstractRender, renderAttributes);
  }

  protected static void setPaint(Graphics2D graphics, int flags, double unit, double inclination, Point2D pointTip, Color[] paint_color, int ticks_unit) {
    double norm = (unit * beamspace * flags) / Math.sqrt(inclination * inclination + ticks_unit * ticks_unit);
    Point2D point = new Point2D.Double(pointTip.getX() + inclination * norm, pointTip.getY() + ticks_unit * norm);
    if (GlobalSwitch.debugFeaturesOn.isSelected()) {
      graphics.setColor(Color.black);
      Shape shape = new Line2D.Double(point, pointTip);
      graphics.draw(shape);
    }
    graphics.setPaint(new GradientPaint(point, paint_color[0], pointTip, paint_color[1]));
  }

  public double reasonableBeamHeight(int flags) {
    int ivory_unit = renderAttributes.ivory_unit;
    Stem stem = renderAttributes.stem;
    return ivory_unit * stem.signature * (1 - 0.4 * (1 - Math.pow(0.5, flags - 1)));
  }

  @Override
  protected void drawDuration(Graphics2D graphics, int ticks, List<Note> list) { // indicate note duration with box
    int index = list.size() - 1;
    Note note = list.get(index);
    if (1 < note.getTicks()) {
      for (Note prev : list.subList(0, index))
        ticks += prev.getTicks();
      drawDuration(graphics, ticks, note);
    }
  }

  // Rectangle2D.Double does not look so good because of soft edges
  // Rectangle2D myRectangle = new Rectangle2D.Double(cix, Math.min(tip, ciy) + 1, 1 + myAbstractFrame.zoom / 3., Math.abs(ciy - tip));
  // myGraphics.fill(myRectangle);
  final void drawStems(Graphics2D graphics, double cix_offset, List<Note> list, int[] myTips) {
    int ticks_unit = renderAttributes.ticks_unit;
    Stem stem = renderAttributes.stem;
    double line_width = renderAttributes.stemLineWidth();
    // ---
    int cor = stem.equals(Stem.DN) ? -1 : 0;
    int ticks = 0;
    int count = 0;
    for (Note note : list) {
      int ivory = note.getTone().ivory().ivory();
      double cix = cix_offset + ticks * ticks_unit;
      double ciy = renderAttributes.locationY(ivory);
      int tip = myTips[count] + cor;
      Rectangle2D rectangle2D = new Rectangle2D.Double(cix, Math.min(tip, ciy) + 1, line_width, Math.abs(ciy - tip));
      graphics.fill(rectangle2D);
      ticks += note.getTicks();
      ++count;
    }
  }

  @Override
  protected void drawFlagBeamStem(Graphics2D graphics, int ticks, List<Note> list) {
    if (1 == list.size()) // draw stem and flags
      drawFlagStem(graphics, ticks, list.get(0));
    else
      drawBeamStem(graphics, ticks, list);
  }

  abstract void drawBeamStem(Graphics2D graphics, int segkey, List<Note> list);
}
