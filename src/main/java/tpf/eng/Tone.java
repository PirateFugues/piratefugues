// code by jph
package tpf.eng;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import sys.GlobalAssert;
import sys.mat.IntRange;

/** immutable, hashCode and equals are from Object */
public final class Tone implements Serializable {
  private static final IntRange ALTER_RANGE = new IntRange(-2, 2).getMaxInclusive();
  /** native accidentals
   * text format compatible */
  private static final String[] ACCIDENTAL = { "$", "&", "", "#", "x" };
  /** other unicode characters related to accidentals are
   * x=\u00D7 multiplication sign
   * x=\u2A2F cross prod */
  public static final String flatUnicode = "\u266D";
  public static final String sharpUnicode = "\u266F";
  public static final String neutralUnicode = "\u266E";
  private static final String[] ACCIDENTAL_Unicode = { "$", flatUnicode, "", sharpUnicode, "\u00D7" }; // double sharp \u266F\u266F
  private static final String[] ACCIDENTAL_Absolute = { "$", "&", neutralUnicode, "#", "\u00D7" }; // double sharp \u266F\u266F
  private static final String[] ACCIDENTAL_AbsoluteUnicode = { "$", flatUnicode, neutralUnicode, sharpUnicode, "\u00D7" }; // double sharp \u266F\u266F

  private static int uniqueHash(int ivory, int alter) {
    return ivory * 5 + alter;
  }

  private static final Map<Integer, Tone> MAP = new HashMap<>();

  public static Tone from(int ivory, int alter) {
    GlobalAssert.of(ALTER_RANGE.contains(alter));
    int key = uniqueHash(ivory, alter);
    if (!MAP.containsKey(key))
      MAP.put(key, new Tone(ivory, alter));
    return MAP.get(key);
  }

  private final Ivory ivory;
  /** 0 is middle c, 2 is d above that c ... */
  public final int pitch;
  public final Diatone diatone;
  /** -2, -1, 0, 1, 2 */
  public final int alter;

  /** call only in from(), otherwise havoc
   * 
   * @param _ivory
   * @param alter */
  private Tone(int _ivory, int alter) {
    if (ALTER_RANGE.contains(alter)) { // -2 <= alter && alter <= 2) {
      ivory = Ivory.from(_ivory);
      pitch = ivory.white() + alter;
      diatone = Diatones.fromIvory(_ivory);
      this.alter = alter;
      getAccidental();
    } else
      throw new RuntimeException("alter is out of bounds " + alter);
  }

  public Ivory ivory() {
    return ivory;
  }

  public Tone getMod12() {
    return Tones.mod12(diatone, alter);
  }

  public boolean hasNoAccidentals() {
    return alter == 0;
  }

  public String getAccidental() {
    return ACCIDENTAL[alter + 2];
  }

  public String getAccidentalUnicode() {
    return ACCIDENTAL_Unicode[alter + 2];
  }

  public String getAccidentalAbsolute() {
    return ACCIDENTAL_Absolute[alter + 2];
  }

  public String getAccidentalAbsoluteUnicode() {
    return ACCIDENTAL_AbsoluteUnicode[alter + 2];
  }

  public static String getAccidental(int alter) {
    return ACCIDENTAL[alter + 2];
  }

  public final Tone transposeByOctaves(int octaves) {
    return from(ivory.ivory() + octaves * 7, alter);
  }

  public String toIvoryAccidentalString() {
    return diatone + getAccidental();
  }

  /** Value suitable for display in html.
   * Characters are subject to change in later versions.
   * 
   * @return */
  public String toIvoryAccidentalUnicode() {
    return diatone + ACCIDENTAL_Unicode[alter + 2];
  }

  @Override
  public String toString() {
    return toIvoryAccidentalString() + ivory.octave();
  }

  @Override
  public int hashCode() {
    return uniqueHash(ivory.ivory(), alter);
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Tone) {
      Tone tone = (Tone) object;
      return hashCode() == tone.hashCode();
    }
    return false;
  }
}
