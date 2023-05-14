// code by jph
package tpf.eng.sca;

import tpf.eng.Tone;
import tpf.eng.dia.Hepta;

/** represents key signature in sequence of increasing fifth's */
public enum KeySignature {
  Cb, //
  Gb, //
  Db, //
  Ab, //
  Eb, //
  Bb, //
  F, //
  C, //
  G, //
  D, //
  A, //
  E, //
  B, //
  Fs, //
  Cs, //
  ;

  // ---
  private static final int MIDDLE = 7;

  /** inverse to itself, because 7*7 = 49 mod 12 = 1 */
  public static int invert(int value) {
    return Math.floorMod(value * 7 + 6, 12) - 6;
  }

  public static KeySignature fromType(int type) {
    return values()[type + MIDDLE];
  }

  public static KeySignature fromTonic(int tonic) {
    return fromType(invert(tonic));
  }

  // ---
  /** -7, -6, ..., -1, 0, 1, ..., 6, 7 */
  private final int type;
  /** -6, -5, ..., 5 */
  private final int tonic;
  public final Hepta hepta; // mildly redundant to diatonicScale
  private final DiatonicScale diatonicScale;
  private final ChromaticScale chromaticScale;

  private KeySignature() {
    this.type = ordinal() - MIDDLE;
    tonic = invert(type());
    hepta = Hepta.fromType(type());
    diatonicScale = new DiatonicScale(type());
    chromaticScale = new ChromaticScale(type(), 4);
  }

  public String getAccidentalsUnicode() {
    if (type() == 0)
      return "";
    return 0 < type() ? type() + Tone.sharpUnicode : -type() + Tone.flatUnicode;
  }

  public String toStringUnicode() {
    return QuintenZirkel.byOrdinal(type()).toIvoryAccidentalUnicode().toUpperCase();
  }

  public int type() {
    return type;
  }

  public int tonic() {
    return tonic;
  }

  public DiatonicScale diatonicScale() {
    return diatonicScale;
  }

  public ChromaticScale chromaticScale() {
    return chromaticScale;
  }
}
