package snf.par;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.ArgMin;
import ch.alpine.tensor.ext.EditDistance;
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
      LIST.add(new VoicePlayalongParam(MidiInstrument.NYLON_GUITAR));
      LIST.add(new VoicePlayalongParam(MidiInstrument.JAZZ_GUITAR));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FINGER_BASS));
      LIST.add(new VoicePlayalongParam(MidiInstrument.VIOLIN));
      LIST.add(new VoicePlayalongParam(MidiInstrument.ORCHESTRAL_HARP));
      LIST.add(new VoicePlayalongParam(MidiInstrument.OBOE));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FRENCH_HORN));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FLUTE));
      LIST.add(new VoicePlayalongParam(MidiInstrument.PAN_FLUTE));
    }
  }

  private static VoicePlayalongParam silence() {
    return new VoicePlayalongParam(PlayerTitle.SILENCE);
  }

  // ---
  public String name;
  public Boolean humanPlay = false;
  public MidiInstrument midiInstrument;

  public VoicePlayalongParam(MidiInstrument midiInstrument) {
    this.name = FriendlyFormat.toCamelCase(midiInstrument.name());
    this.midiInstrument = midiInstrument;
  }

  private VoicePlayalongParam(String name) {
    this.name = name;
    humanPlay = true;
    midiInstrument = null;
  }

  public static VoicePlayalongParam getPlayer(String name) {
    int index = ArgMin.of(LIST.stream() //
        .map(v -> v.name) //
        .map(EditDistance.function(name)) //
        .toList());
    return LIST.get(index);
  }
}
