// code by jph
package tpf.gui.eng;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

import ch.alpine.sonata.Stem;

abstract class CoreRender extends AbstractRender {
  private static Path2D getFlagPath(int unit, double cix, double ciy) {
    Path2D path2D = new Path2D.Double();
    path2D.moveTo(cix, ciy);
    path2D.lineTo(cix, ciy + unit);
    cix += unit;
    path2D.lineTo(cix, ciy + 5 / (double) 3 * unit);
    path2D.lineTo(cix, ciy + 4 * unit);
    double cjx = cix + 0.5 * unit;
    path2D.lineTo(cjx, ciy + 2 * unit);
    path2D.lineTo(cjx, ciy + unit);
    path2D.closePath();
    return path2D;
  }

  @Override
  protected final void drawFlagStem(Graphics2D graphics, RenderAttributes renderAttributes) {
    int ivory_unit = renderAttributes.ivory_unit;
    Stem stem = renderAttributes.stem;
    int flags = renderAttributes.flags;
    Point2D pointTip = renderAttributes.myPointTip;
    final Path2D flagPath = getFlagPath(ivory_unit * stem.signature(), pointTip.getX(), pointTip.getY());
    AbstractBeam.fillBeams(graphics, flagPath, flags, stem.signature() * ivory_unit);
  }
}
