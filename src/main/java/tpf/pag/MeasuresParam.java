package tpf.pag;

import java.util.stream.IntStream;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

@ReflectionMarker
public class MeasuresParam {
  public Tensor measures = Tensors.vector(0);
  public Scalar readAhead = RealScalar.of(0.2);

  public int pageOf(Scalar measure) {
    int[] array = IntStream.range(0, measures.length()).filter(i -> Scalars.lessEquals(measures.Get(i), measure)).toArray();
    return array.length == 0 //
        ? 0
        : array[array.length - 1];
  }

  public int pageOf(long tickPosition, int measure) {
    return pageOf(RationalScalar.of(tickPosition, measure).add(readAhead));
  }
}
