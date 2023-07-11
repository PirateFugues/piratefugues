package tpf.pag;

import ch.alpine.bridge.lang.SI;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import mid.InstrumentSelection;
import mid.MidiInstrument;

@ReflectionMarker
public class PagesParam {
  public Tensor measures = Tensors.vector(0);
  public Boolean instrument_override = false;
  public final InstrumentSelection instrumentSelection = new InstrumentSelection(MidiInstrument.OBOE);
  @FieldSlider(showValue = true)
  @FieldClip(min = "20", max = "160")
  public Integer bpm = 80;

  public Scalar bpm() {
    return SI.PER_MINUTE.quantity(bpm);
  }
}
