// code by jph
package tpf.eng.tri;

import java.util.Map.Entry;

import eng.DiatoneAlter;
import eng.KeySignature;
import eng.Natur;
import eng.Scale;
import eng.Tone;
import eng.Triad;
import eng.TriadFormat;

public final class ChromaticFormat extends TriadFormat {
  public ChromaticFormat(KeySignature keySignature, ChromaticTriads chromaticTriads) {
    Scale scale = keySignature.chromaticScale();
    for (Entry<Natur, DiatoneAlter> entry : scale.map().entrySet()) {
      Natur natur = entry.getKey();
      DiatoneAlter diatoneAlter = entry.getValue();
      int pitch = natur.ordinal();
      put(Triad.major(pitch), chromaticTriads.major(diatoneAlter));
      put(Triad.minor(pitch), chromaticTriads.minor(diatoneAlter));
      put(Triad.diminished(pitch), chromaticTriads.diminished(diatoneAlter));
      put(Triad.majorSixth(pitch), chromaticTriads.majorSixth(diatoneAlter));
    }
    for (int type : new int[] { -1, 0, 1 }) {
      int pitch = keySignature.tonic() + type * 7;
      DiatoneAlter diatoneAlter = scale.getTone(pitch).diatoneAlter();
      put(Triad.diminishedSeventh(pitch), chromaticTriads.diminishedSeventh(diatoneAlter));
    }
    for (int type : new int[] { -1, 0, 1, 2 }) {
      int pitch = keySignature.tonic() + type * 7;
      Tone tone = scale.getTone(pitch);
      put(Triad.augmented(pitch), chromaticTriads.augmented(tone.diatoneAlter()));
    }
  }
}
