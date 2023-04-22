// code by jph
package tpf.eng.tri;

import tpf.eng.Tone;

public class ChromaticAscii extends ChromaticText {
  @Override
  String getString(Tone tone) {
    return tone.toIvoryAccidentalString().toUpperCase();
    // return myNote.getMatch().upperCase + myNote.getAccidental();
  }

  @Override
  char oChar() {
    return 'o';
  }

  @Override
  char six() {
    return '6';
  }

  @Override
  char seven() {
    return '7';
  }
}
