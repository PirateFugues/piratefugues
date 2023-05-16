// code by jph
package tpf.eng.dia;

import eng.Tone;

public class ChromaticHeptaAscii extends ChromaticHepta {
  public ChromaticHeptaAscii(int ref) {
    super(ref);
  }

  @Override
  String forTone(Tone tone) {
    return tone.toIvoryAccidentalString();
  }
}
