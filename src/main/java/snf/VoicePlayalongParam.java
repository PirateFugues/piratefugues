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
      LIST.add(new VoicePlayalongParam(MidiInstrument.GRAND_PIANO));
      LIST.add(new VoicePlayalongParam(MidiInstrument.HAPSICHORD));
      LIST.add(new VoicePlayalongParam(MidiInstrument.VIBRAPHONE));
      LIST.add(new VoicePlayalongParam(MidiInstrument.MARIMBA));
      LIST.add(new VoicePlayalongParam(MidiInstrument.CHURCH_ORGAN));
      // LIST.add(new VoicePlayalongParam(MidiInstrument.GRAND_PIANO, Dynamic.PPP));
      LIST.add(new VoicePlayalongParam(MidiInstrument.NYLON_GUITAR));
      LIST.add(new VoicePlayalongParam(MidiInstrument.JAZZ_GUITAR));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FINGER_BASS));
      // LIST.add(new VoicePlayalongParam(MidiInstrument.JAZZ_GUITAR, Dynamic.PP));
      LIST.add(new VoicePlayalongParam(MidiInstrument.VIOLIN));
      LIST.add(new VoicePlayalongParam(MidiInstrument.OBOE));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FRENCH_HORN));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FLUTE));
    }
  }

  private static VoicePlayalongParam silence() {
    return new VoicePlayalongParam(PlayerTitle.SILENCE);
  }

  // ---
  public String name;
  public Boolean humanPlay = false;
  public MidiInstrument midiInstrument;
  // public Dynamic dynamic;

  public VoicePlayalongParam(MidiInstrument midiInstrument) {
    this.name = StaticHelper.toCamelCase(midiInstrument.name());
    this.midiInstrument = midiInstrument;
    // this.dynamic = dynamic;
  }

  private VoicePlayalongParam(String name) {
    this.name = name;
    humanPlay = true;
    midiInstrument = null;
    // dynamic = Dynamic.PPP;
  }
}
