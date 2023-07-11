package tpf.pag;

import java.util.stream.IntStream;

import ch.alpine.bridge.lang.SI;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import mid.InstrumentSelection;
import mid.MidiInstrument;

@ReflectionMarker
public class PagesParam {
  public Tensor measures = Tensors.vector(0);
  public Scalar readAhead = RealScalar.of(0.2);
  public Boolean instrument_override = false;
  public final InstrumentSelection instrumentSelection = new InstrumentSelection(MidiInstrument.OBOE);
  @FieldSlider(showValue = true)
  @FieldClip(min = "20", max = "240")
  public Integer bpm = 80;
  // @FieldSlider(showValue = true)
  // @FieldClip(min = "20", max = "127")
  // public Integer vel = 100;

  public Scalar bpm() {
    return SI.PER_MINUTE.quantity(bpm);
  }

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
