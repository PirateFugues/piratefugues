// code by jph
package tpf.gui.eng;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;

import tpf.eng.Note;
import tpf.eng.mus.Stem;

final class LinearBeam extends PrintedBeam {
  LinearBeam(AbstractRender abstractRender, RenderAttributes renderAttributes) {
    super(abstractRender, renderAttributes);
  }

  private static Path2D getBeamPath(double unit, double inclination, int ticks, int ticks_unit, double cix, double ciy) {
    Path2D path2D = new Path2D.Double();
    path2D.moveTo(cix, ciy);
    path2D.lineTo(cix, ciy + unit);
    cix += ticks * ticks_unit;
    path2D.lineTo(cix, ciy - inclination * ticks + unit);
    path2D.lineTo(cix, ciy - inclination * ticks);
    path2D.closePath();
    return path2D;
  }

  @Override
  void drawBeamStem(Graphics2D graphics, int segkey, List<Note> myList) {
    int ticks_unit = renderAttributes.ticks_unit;
    int ivory_zero = renderAttributes.ivory_zero;
    int ivory_unit = renderAttributes.ivory_unit;
    Stem stem = renderAttributes.stem;
    double slope_damping = renderAttributes.slope_damping * 0.1; // 0.5;
    // ---
    double cix_offset = stemOffsetX(HeadType.s2);
    cix_offset += ticks_unit * 0.5;
    cix_offset += segkey * ticks_unit;
    double inclination = 0;
    {
      double ivory_mean = 0;
      double location = 0;
      for (Note note : myList) {
        ivory_mean += note.getTone().ivory().ivory();
        location += note.getTicks();
      }
      ivory_mean /= myList.size();
      location *= -0.5;
      // ---
      double total = 0;
      for (Note note : myList) {
        double weight = location + note.getTicks() * 0.5;
        inclination += (note.getTone().ivory().ivory() - ivory_mean) * weight;
        total += weight * weight;
        location += note.getTicks();
      }
      inclination *= ivory_unit / total;
      inclination *= slope_damping;
    }
    // ---
    double shift_max = -1e6;
    int ticks = 0;
    for (Note note : myList) {
      shift_max = Math.max(shift_max, (note.getTone().ivory().ivory() * ivory_unit + stem_height - inclination * ticks) * stem.signature);
      ticks += note.getTicks();
    }
    int ticks_last = ticks - myList.get(myList.size() - 1).getTicks();
    int offset = (int) Math.round(shift_max * stem.signature);
    // --- draw bars
    int flags = getFlags(myList.get(0).getTicks());
    double unit = reasonableBeamHeight(flags);
    // ---
    setPaint(graphics, flags, unit, //
        inclination, //
        new Point2D.Double(cix_offset, ivory_zero - offset), renderAttributes.getColors(), ticks_unit);
    fillBeams(graphics, getBeamPath(unit, inclination, ticks_last, ticks_unit, cix_offset, ivory_zero - offset), flags, unit);
    // ---
    int[] myTips = new int[myList.size()];
    ticks = 0;
    int count = 0;
    for (Note note : myList) {
      myTips[count] = (int) Math.round(ivory_zero - offset - inclination * ticks);
      ticks += note.getTicks();
      ++count;
    }
    // ---
    drawStems(graphics, cix_offset, myList, myTips);
  }
}
