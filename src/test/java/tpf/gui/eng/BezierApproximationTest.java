package tpf.gui.eng;

import java.util.Arrays;
import java.util.List;

import ch.alpine.sophus.crv.BezierFunction;
import ch.alpine.sophus.lie.rn.RnBiinvariantMean;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.sca.Chop;
import junit.framework.TestCase;

public class BezierApproximationTest extends TestCase {
  public void testSimple() {
    List<Double> asList = Arrays.asList(1.0, 2.0, 3.0, 1.0);
    List<Double> list = BezierApproximation.curve(asList, 8);
    Tensor vector = Tensors.vector(asList);
    ScalarTensorFunction scalarTensorFunction = BezierFunction.of(RnBiinvariantMean.INSTANCE, vector);
    Tensor tensor = Subdivide.of(0, 1, 8).map(scalarTensorFunction);
    Chop._10.requireClose(Tensors.vector(list), tensor);
  }
}
