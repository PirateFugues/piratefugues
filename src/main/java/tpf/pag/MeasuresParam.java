package tpf.pag;

import java.util.stream.IntStream;

import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

@ReflectionMarker
public class MeasuresParam {
  public Tensor measures = Tensors.vector(0);
  // TODO TPF soon obsolete, if page turning animation is done
  @FieldSelectionArray({ "1/5", "1/4", "1/3", "1/2" })
  public Scalar readAhead = RationalScalar.of(1, 4);

  public int pageOf(Scalar measure) {
    int[] array = IntStream.range(0, measures.length()) //
        .filter(i -> Scalars.lessEquals(measures.Get(i), measure.add(readAhead))) //
        .toArray();
    return array.length == 0 //
        ? 0
        : array[array.length - 1];
  }
  // public int pageOf(long tickPosition, int measure) {
  // return pageOf(tickPosition, measure));
  // }
}
