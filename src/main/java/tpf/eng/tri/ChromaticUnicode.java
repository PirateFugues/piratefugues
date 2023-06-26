// code by jph
package tpf.eng.tri;

import eng.Tone;

public class ChromaticUnicode extends ChromaticText {
  public static String of(Tone tone) {
    return tone.diatoneAlter().toStringUnicode().toUpperCase();
  }

  @Override
  String getString(Tone tone) {
    return of(tone); // .toIvoryAccidentalUnicode().toUpperCase();
  }

  @Override
  char oChar() {
    return '\u00B0'; // DEGREE SIGN
  }

  @Override
  char six() {
    return '6'; // SUPERSCRIPT SIX 2076
  }

  @Override
  char seven() {
    return '7'; // SUPERSCRIPT SEVEN 2077
  }
}
