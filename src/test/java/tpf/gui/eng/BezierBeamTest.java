// code by jph
package tpf.gui.eng;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.itp.BezierFunction;
import ch.alpine.tensor.itp.LinearBinaryAverage;
import ch.alpine.tensor.sca.Chop;

class BezierBeamTest {
  @Test
  void testSimple() {
    List<Double> asList = List.of(1.0, 2.0, 3.0, 1.0);
    List<Double> list = BezierBeam.curve(asList, 8);
    Tensor vector = Tensors.vector(asList);
    ScalarTensorFunction scalarTensorFunction = new BezierFunction(LinearBinaryAverage.INSTANCE, vector);
    Tensor tensor = Subdivide.of(0, 1, 8).maps(scalarTensorFunction);
    Chop._10.requireClose(Tensors.vector(list), tensor);
  }
}
