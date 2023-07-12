package tpf.pag;

import java.util.ArrayList;
import java.util.List;

import ch.alpine.bridge.lang.SI;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import eng.Voice;
import eng.scr.Score;

@ReflectionMarker
public class PagesParam {
  @FieldSlider(showValue = true)
  @FieldClip(min = "20", max = "240")
  public Integer bpm = 80;
  public final MeasuresParam measuresParam = new MeasuresParam();
  public final List<VoicePlayalongParam> voicePlayalong = new ArrayList<>();

  public PagesParam(Score score) {
    for (Voice voice : score.voices) {
      voicePlayalong.add(new VoicePlayalongParam(voice.midiInstrument));
    }
  }

  public Scalar bpm() {
    return SI.PER_MINUTE.quantity(bpm);
  }
}
