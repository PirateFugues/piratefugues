// code by jph
package tpf.eng.dia;

import tpf.eng.Tone;

public class ChromaticHeptaUnicode extends ChromaticHepta {
  public ChromaticHeptaUnicode(int ref) {
    super(ref);
  }

  @Override
  String forTone(Tone tone) {
    return tone.toIvoryAccidentalUnicode();
  }
}
