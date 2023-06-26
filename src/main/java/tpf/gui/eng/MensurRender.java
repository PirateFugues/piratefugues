package tpf.gui.eng;

import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import eng.Alter;
import eng.KeySignature;
import eng.Note;
import eng.Stem;

class MensurRender extends CoreRender {
  static AffineTransform rotation = new AffineTransform();
  static {
    rotation.concatenate(AffineTransform.getRotateInstance(Math.PI / 4));
    rotation.concatenate(AffineTransform.getScaleInstance(Math.sqrt(0.5), Math.sqrt(0.5)));
  }

  private static Path2D getHeadPath(int ivory_unit, double cix, double ciy, boolean compl) {
    Path2D path2D = new Path2D.Double();
    if (compl) {
      path2D.moveTo(1, 0);
      path2D.lineTo(0, 1);
      path2D.lineTo(-1, 0);
      path2D.lineTo(0, -1);
      path2D.closePath();
    } else {
      final double inx = 0.8;
      final double iny = 0.4;
      path2D.moveTo(inx, iny);
      path2D.lineTo(inx, -iny);
      path2D.lineTo(-inx, -iny);
      path2D.lineTo(-inx, iny);
      path2D.lineTo(1, iny);
      path2D.lineTo(1, 1);
      path2D.lineTo(-1, 1);
      path2D.lineTo(-1, -1);
      path2D.lineTo(1, -1);
      path2D.lineTo(1, iny);
      path2D.closePath();
      path2D.transform(rotation);
    }
    path2D.transform(new AffineTransform( //
        ivory_unit + 1, 0, 0, ivory_unit + 1, cix, ciy));
    return path2D;
  }

  @Override
  public Shape protected_paintHead(Graphics2D graphics, RenderAttributes renderAttributes) {
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    int quarter = renderAttributes.quarter;
    int ivory_unit = renderAttributes.ivory_unit;
    Path2D path2D = getHeadPath( //
        ivory_unit, point.getX(), point.getY(), note.getTicks() < quarter * 2);
    graphics.fill(path2D);
    // ---
    drawAccid(graphics, renderAttributes);
    return path2D;
  }

  protected static void drawAccid(Graphics2D graphics, RenderAttributes renderAttributes) { // decorations: dot, precise duration, accidental
    int ivory_unit = renderAttributes.ivory_unit;
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    KeySignature keySignature = renderAttributes.keySignature;
    Stem stem = renderAttributes.stem;
    // ---
    double end = ivory_unit * ModernRender.fac[0]; // introduced to reproduce old behaviour, not very elegant
    double pfy = point.getY() + (1 - stem.signature() * 3) * ivory_unit;
    // ---
    if (!keySignature.diatonicScale().containsExact(note.tone().diatoneAlter())) {
      String string = note.tone().diatoneAlter().alter().getAccidental();
      if (string.isEmpty())
        string = Alter.neutralUnicode;
      graphics.drawString(string, //
          (float) (point.getX() - ivory_unit - end), //
          (float) (pfy));
    }
  }

  @Override
  protected Rectangle2D getBounds(RenderAttributes renderAttributes, HeadType headType) {
    double wid = renderAttributes.ivory_unit;
    return new Rectangle2D.Double(-wid, -wid, 2 * wid, 2 * wid);
  }
}
