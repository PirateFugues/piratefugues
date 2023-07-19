package snf;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import mid.MidiInstrument;

@ReflectionMarker
public class VoicePlayalongParam {
  public static final List<VoicePlayalongParam> LIST = new LinkedList<>();
  static {
    {
      LIST.add(silence());
      LIST.add(new VoicePlayalongParam(MidiInstrument.VIOLIN, 20));
      LIST.add(new VoicePlayalongParam(MidiInstrument.OBOE, 21));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FRENCH_HORN, 22));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FLUTE, 23));
    }
  }

  private static VoicePlayalongParam silence() {
    return new VoicePlayalongParam(PlayerTitle.SILENCE);
  }

  // ---
  public String name;
  public Boolean humanPlay = false;
  public MidiInstrument midiInstrument;
  public Integer velocity;

  public VoicePlayalongParam( //
      MidiInstrument midiInstrument, int velocity) {
    this.name = StaticHelper.toCamelCase(midiInstrument.name());
    this.midiInstrument = midiInstrument;
    this.velocity = velocity;
  }

  private VoicePlayalongParam(String name) {
    this.name = name;
    humanPlay = true;
    midiInstrument = null;
    velocity = 99;
  }
}
