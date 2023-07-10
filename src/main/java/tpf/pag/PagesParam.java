package tpf.pag;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import mid.InstrumentSelection;

@ReflectionMarker
public class PagesParam {
  public Tensor measures = Tensors.vector(0);
  public Boolean instrument_override = false;
  public final InstrumentSelection instrumentSelection = new InstrumentSelection();
}
