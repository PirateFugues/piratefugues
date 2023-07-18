package snf;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import eng.Dynamic;
import mid.InstrumentSelection;
import mid.MidiInstrument;

@ReflectionMarker
public class VoicePlayalongParam {
  public Boolean humanPlay = true;
  public final InstrumentSelection instrumentSelection;
  public Dynamic dynamic = Dynamic.MF;

  public VoicePlayalongParam(MidiInstrument midiInstrument) {
    instrumentSelection = new InstrumentSelection(midiInstrument);
  }
  
  public static void main(String[] args) {
    
  }
}
