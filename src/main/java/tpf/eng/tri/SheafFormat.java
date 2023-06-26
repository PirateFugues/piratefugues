// code by jph
package tpf.eng.tri;

import eng.Harmony;
import eng.KeyMode;
import eng.KeySignature;
import eng.Natur;
import eng.Triad;
import eng.TriadFormat;
import tpf.dat.cad.CadenceStatic;
import tpf.dep.Score;

/** Upon changing the {@link SheafFormat}, {@link CadenceStatic} rebuilds the CadenceDatabase. */
public class SheafFormat extends TriadFormat {
  private static final String[] roman = new String[] { "i", "v", "ii", "vi", "iii", "vii", "iv" };
  private static final String[] subdom = new String[] { "sh", "sp", "sq", "st", "sd", "sm", "dz", "dm", "dd", "dt", "dq", "dp" };

  private static String getRoman(int type) {
    return roman[Math.floorMod(type, roman.length)];
  }

  public static SheafFormat from(Score score) {
    return new SheafFormat(score.keySignature, score.keyMode());
  }

  public final KeyMode keyMode; // here to add value to ChordFormat

  public SheafFormat(KeySignature keySignature, KeyMode keyMode) {
    this.keyMode = keyMode;
    final int ordinal = keyMode.ordinal();
    int count = 0;
    for (Harmony myHarmony : Harmony.values()) {
      final int type = myHarmony.type();
      final String myString;
      if (Natur.mod12(type + ordinal) < 7) {
        myString = getRoman(count);
        ++count; // hack
      } else
        myString = subdom[type + 6];
      final int _pitch = keySignature.tonic() + keyMode.tonic + myHarmony.tonic();
      Natur pitch = Natur.fromPitch(_pitch);
      put(Triad.major(pitch), myString.toUpperCase());
      put(Triad.minor(pitch), myString.toLowerCase());
      put(Triad.diminished(pitch), myString.toUpperCase() + 'o');
      put(Triad.majorSixth(pitch), myString.toUpperCase() + '6');
    }
    for (int type : new int[] { -1, 0, 1 }) {
      int _pitch = keySignature.tonic() + keyMode.tonic + type * 7;
      Natur pitch = Natur.fromPitch(_pitch);
      put(Triad.diminishedSeventh(pitch), getRoman(type).toUpperCase() + "o7");
    }
    for (int type : new int[] { -1, 0, 1, 2 }) {
      int _pitch = keySignature.tonic() + keyMode.tonic + type * 7;
      Natur pitch = Natur.fromPitch(_pitch);
      put(Triad.augmented(pitch), getRoman(type).toUpperCase() + "+");
    }
    check();
  }
}
