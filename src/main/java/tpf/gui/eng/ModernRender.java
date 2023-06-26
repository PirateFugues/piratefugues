// code by jph
package tpf.gui.eng;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import eng.Alter;
import eng.KeySignature;
import eng.Note;
import eng.Stem;

public class ModernRender extends CoreRender {
  static final double Math_PI2 = Math.PI * 2;
  static final double[] fac = { 1.33747, -0.413728, -0.265968, -0.859803 };
  static final AffineTransform ellipse = new AffineTransform(fac);

  /** @param ivory_unit typically is in the range of 2, 3, ..., 6
   * @return */
  public static Polygon getHeadPolygon(int ivory_unit, int cix, int ciy) {
    Polygon polygon = new Polygon();
    final double dt = 0.1 * Math.max(6 - ivory_unit, 1); // unit is typically in the range of 2...6
    for (double t = 0; t < Math_PI2; t += dt) {
      double ct = Math.cos(t);
      double st = Math.sin(t);
      polygon.addPoint( //
          cix + (int) Math.round(ivory_unit * (fac[0] * ct + fac[2] * st)), //
          ciy + (int) Math.round(ivory_unit * (fac[1] * ct + fac[3] * st)));
    }
    return polygon;
  }

  public static Path2D getHeadPath(int pitch_unit, double cix, double ciy) {
    Path2D path2D = new Path2D.Double();
    path2D.moveTo(1, 0);
    final double dt = 0.15 * Math.max(6 - pitch_unit, 1); // unit is typically in the range of 2...6
    for (double t = dt; t < Math_PI2; t += dt)
      path2D.lineTo(Math.cos(t), Math.sin(t));
    path2D.closePath();
    path2D.transform(ellipse);
    path2D.transform(new AffineTransform(pitch_unit, 0, 0, pitch_unit, cix, ciy));
    return path2D;
  }

  @Override
  public Shape protected_paintHead(Graphics2D graphics, RenderAttributes renderAttributes) {
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    int quarter = renderAttributes.quarter;
    int ivory_unit = renderAttributes.ivory_unit;
    double line_width = // myRenderAttributes.stemLineWidth();
        renderAttributes.measureLineWidth(); // reuse is sort of an abuse
    // ---
    Path2D path2D = getHeadPath(ivory_unit, point.getX(), point.getY());
    if (note.getTicks() < quarter * 2)
      graphics.fill(path2D);
    else {
      Stroke stroke = graphics.getStroke();
      BasicStroke basicStroke = new BasicStroke((float) line_width);
      graphics.setStroke(basicStroke);
      graphics.draw(path2D);
      graphics.setStroke(stroke);
    }
    // ---
    int whole = quarter * 4;
    if (2 * whole <= note.getTicks()) { // breve
      double notedx = ivory_unit * fac[0];
      {
        Rectangle2D rectangle2D = new Rectangle2D.Double( //
            point.getX() + notedx, //
            point.getY() - ivory_unit - line_width, //
            line_width, //
            2 * ivory_unit + 2 * line_width);
        graphics.fill(rectangle2D);
      }
      {
        Rectangle2D rectangle2D = new Rectangle2D.Double( //
            point.getX() - notedx - line_width, //
            point.getY() - ivory_unit - line_width, //
            line_width, //
            2 * ivory_unit + 2 * line_width);
        graphics.fill(rectangle2D);
      }
    }
    // ---
    drawAccid(graphics, renderAttributes);
    return path2D;
  }

  protected void drawAccid(Graphics2D graphics, RenderAttributes renderAttributes) { // decorations: dot, precise duration, accidental
    int ivory_unit = renderAttributes.ivory_unit;
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    KeySignature keySignature = renderAttributes.keySignature;
    Stem stem = renderAttributes.stem;
    // ---
    double pfy = point.getY() + (1 - stem.signature() * 3) * ivory_unit;
    // ---
    if (!keySignature.diatonicScale().containsExact(note.tone().diatoneAlter())) {
      String string = note.tone().diatoneAlter().alter().getAccidental();
      if (string.isEmpty())
        string = Alter.neutralUnicode;
      // ---
      Rectangle2D rectangle2D = getBounds(graphics.getFont(), string);
      graphics.drawString(string, //
          (float) (point.getX() - rectangle2D.getWidth() * 0.5 - 1), //
          (float) (pfy));
    }
  }

  @Override
  protected Rectangle2D getBounds(RenderAttributes myRenderAttributes, HeadType myHeadType) {
    int ivory_unit = myRenderAttributes.ivory_unit;
    double pix = ivory_unit * fac[0];
    return new Rectangle2D.Double(-pix, -ivory_unit, 2 * pix, 2 * ivory_unit);
  }
}
