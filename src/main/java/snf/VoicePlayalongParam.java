package snf;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import eng.Dynamic;
import mid.MidiInstrument;

@ReflectionMarker
public class VoicePlayalongParam {
  public static final List<VoicePlayalongParam> LIST = new LinkedList<>();
  static {
    {
      LIST.add(silence());
      LIST.add(new VoicePlayalongParam(MidiInstrument.VIOLIN, Dynamic.P));
      LIST.add(new VoicePlayalongParam(MidiInstrument.OBOE, Dynamic.MF));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FRENCH_HORN, Dynamic.MF));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FLUTE, Dynamic.MF));
    }
  }

  private static VoicePlayalongParam silence() {
    return new VoicePlayalongParam(PlayerTitle.SILENCE);
  }

  // ---
  public String name;
  public Boolean humanPlay = false;
  public MidiInstrument midiInstrument;
  public Dynamic dynamic;

  public VoicePlayalongParam(MidiInstrument midiInstrument, Dynamic dynamic) {
    this.name = StaticHelper.toCamelCase(midiInstrument.name());
    this.midiInstrument = midiInstrument;
    this.dynamic = dynamic;
  }

  private VoicePlayalongParam(String name) {
    this.name = name;
    humanPlay = true;
    midiInstrument = null;
    dynamic = Dynamic.PPP;
  }
}
