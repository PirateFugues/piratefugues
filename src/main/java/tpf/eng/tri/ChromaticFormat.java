// code by jph
package tpf.eng.tri;

import eng.Tone;
import eng.Triad;
import eng.TriadFormat;
import tpf.eng.sca.KeySignature;
import tpf.eng.sca.Scale;

public final class ChromaticFormat extends TriadFormat {
  public ChromaticFormat(KeySignature keySignature, ChromaticTriads chromaticTriads) {
    Scale scale = keySignature.chromaticScale();
    for (Tone tone : scale.map.values()) {
      int pitch = tone.pitch;
      put(Triad.major(pitch), chromaticTriads.major(tone));
      put(Triad.minor(pitch), chromaticTriads.minor(tone));
      put(Triad.diminished(pitch), chromaticTriads.diminished(tone));
      put(Triad.majorSixth(pitch), chromaticTriads.majorSixth(tone));
    }
    for (int type : new int[] { -1, 0, 1 }) {
      int pitch = keySignature.tonic() + type * 7;
      Tone tone = scale.getTone(pitch);
      put(Triad.diminishedSeventh(pitch), chromaticTriads.diminishedSeventh(tone));
    }
    for (int type : new int[] { -1, 0, 1, 2 }) {
      int pitch = keySignature.tonic() + type * 7;
      Tone tone = scale.getTone(pitch);
      put(Triad.augmented(pitch), chromaticTriads.augmented(tone));
    }
  }
}
