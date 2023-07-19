package snf;

import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import mid.InstrumentSelection;
import mid.MidiInstrument;

@ReflectionMarker
public class VoicePlayalongParam {
  public static final List<VoicePlayalongParam> LIST = new LinkedList<>();
  static {
    {
      LIST.add(silence());
      LIST.add(new VoicePlayalongParam(MidiInstrument.VIOLIN, 100));
      LIST.add(new VoicePlayalongParam(MidiInstrument.OBOE, 100));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FRENCH_HORN, 100));
      LIST.add(new VoicePlayalongParam(MidiInstrument.FLUTE, 100));
    }
  }

  private static VoicePlayalongParam silence() {
    return new VoicePlayalongParam(PlayerTitle.SILENCE);
  }

  // ---
  public final String name;
  public Boolean humanPlay = false;
  public final InstrumentSelection instrumentSelection;
  public int vel;

  public VoicePlayalongParam( //
      MidiInstrument midiInstrument, int vel) {
    this.name = toCamelCase(midiInstrument.name());
    instrumentSelection = new InstrumentSelection(midiInstrument);
    this.vel = vel;
  }

  private VoicePlayalongParam(String name) {
    this.name = name;
    humanPlay = true;
    instrumentSelection = null;
  }

  private static String toCamelCase(String string) {
    return Stream.of(string.split("_")) //
        .map(VoicePlayalongParam::headRest) //
        .collect(Collectors.joining());
  }

  private static String headRest(String string) {
    return string.substring(0, 1) + string.substring(1).toLowerCase();
  }
}
