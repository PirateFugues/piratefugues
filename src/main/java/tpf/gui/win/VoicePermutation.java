// code by jph
package tpf.gui.win;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

@ReflectionMarker
public class VoicePermutation {
  public Tensor permutation = Tensors.vector(0);
}
