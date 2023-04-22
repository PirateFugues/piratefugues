// code by jph
package tpf.gui.eng;

import java.util.List;

import ch.alpine.sophus.crv.BezierFunction;
import ch.alpine.sophus.lie.rn.RnBiinvariantMean;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.io.Primitives;

enum BezierApproximation {
  ;
  /** evaluation of Bezier function at equi-distant samples over the interval [0, 1]
   * 
   * @param list
   * @param samples
   * @return */
  public static List<Double> curve(List<Double> list, int samples) {
    ScalarTensorFunction scalarTensorFunction = BezierFunction.of(RnBiinvariantMean.INSTANCE, Tensors.vector(list));
    Tensor tensor = Subdivide.of(0.0, 1.0, samples).map(scalarTensorFunction);
    return Primitives.toListDouble(tensor);
  }
}
