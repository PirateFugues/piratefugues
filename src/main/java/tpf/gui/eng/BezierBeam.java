// code by jph
package tpf.gui.eng;

import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Stem;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.io.Primitives;
import ch.alpine.tensor.itp.BezierFunction;
import ch.alpine.tensor.itp.LinearBinaryAverage;

final class BezierBeam extends PrintedBeam {
  /** 3 levels of subdivision mean original domain points are spaced by 8 */
  private static final int insert = 8;

  BezierBeam(AbstractRender abstractRender, RenderAttributes renderAttributes) {
    super(abstractRender, renderAttributes);
  }

  @Override
  void drawBeamStem(Graphics2D graphics, int segkey, List<Note> list) {
    int ivory_zero = renderAttributes.ivory_zero;
    int ivory_unit = renderAttributes.ivory_unit;
    int ticks_unit = renderAttributes.ticks_unit;
    Stem stem = renderAttributes.stem;
    // ---
    double cix_offset = stemOffsetX(HeadType.s2);
    cix_offset += ticks_unit * 0.5;
    cix_offset += segkey * ticks_unit; // code redundant to LinBeam
    // ---
    List<Double> curve = new ArrayList<>();
    List<Double> doman = new ArrayList<>();
    int ticks = 0;
    for (Note note : list) {
      doman.add(cix_offset + ticks * ticks_unit);
      curve.add(renderAttributes.locationY(note.tone().ivory().ivory()) - stem_height);
      ticks += note.ticks();
    }
    int samples = (doman.size() - 1) * insert + 1;
    doman = BezierBeam.curve(doman, samples);
    curve = BezierBeam.curve(curve, samples);
    // ---
    {
      int sign = stem.signature(); // myStem.equals(Stem.DN) ? -1 : 1;
      int index = 0;
      int shift = 0;
      for (Note note : list) {
        int target = ivory_zero - (note.tone().ivory().ivory() * ivory_unit + stem_height);
        shift = Math.max(shift, (int) (Math.round(curve.get(index)) - target) * sign);
        ticks += note.ticks();
        index += insert;
      }
      List<Double> curveNew = new LinkedList<>();
      for (double piy : curve)
        curveNew.add(piy - shift * sign);
      curve = curveNew;
    }
    // ---
    int myFirst_ticks = list.get(0).ticks();
    int flags = getFlags(myFirst_ticks);
    // ---
    final double unit = reasonableBeamHeight(flags);
    Path2D path2D = getBeamPath2D(doman, curve, unit);
    // ---
    int betw = list.size() - 1;
    setPaint(graphics, flags, unit, //
        (curve.get(0) - curve.get(curve.size() - 1)) / (myFirst_ticks * betw), //
        new Point2D.Double(doman.get(0), curve.get(0)), renderAttributes.getColors(), ticks_unit);
    fillBeams(graphics, path2D, flags, unit);
    // ---
    int[] myTips = new int[list.size()];
    ticks = 0;
    int index = 0;
    int count = 0;
    for (Note note : list) {
      myTips[count] = (int) Math.round(curve.get(index));
      ticks += note.ticks();
      index += insert;
      ++count;
    }
    // ---
    drawStems(graphics, cix_offset, list, myTips);
  }

  /** evaluation of Bezier function at equi-distant samples over the interval [0, 1]
   * 
   * @param list
   * @param samples
   * @return */
  public static List<Double> curve(List<Double> list, int samples) {
    ScalarTensorFunction scalarTensorFunction = new BezierFunction(LinearBinaryAverage.INSTANCE, Tensors.vector(list));
    Tensor tensor = Subdivide.of(0.0, 1.0, samples).maps(scalarTensorFunction);
    return Primitives.toListDouble(tensor);
  }

  private static Path2D getBeamPath2D(List<Double> doman, List<Double> curve, double unit) {
    Path2D path2D = new Path2D.Double();
    path2D.moveTo(doman.get(0), curve.get(0));
    for (int index = 1; index < doman.size(); ++index)
      path2D.lineTo(doman.get(index), curve.get(index));
    for (int index = doman.size() - 1; 0 <= index; --index)
      path2D.lineTo(doman.get(index), curve.get(index) + unit);
    path2D.closePath();
    return path2D;
  }
}
