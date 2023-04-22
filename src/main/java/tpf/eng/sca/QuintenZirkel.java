// code by jph
package tpf.eng.sca;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import sys.mat.IntRange;
import tpf.eng.Diatone;
import tpf.eng.Natur;
import tpf.eng.Tone;
import tpf.eng.Tones;

/** lists representatives of pitches between 0, 1, ..., 11 with all possible accidentals.
 * useful to construct {@link DiatonicScale} and {@link ChromaticScale} */
public class QuintenZirkel {
  private static final List<Tone> TONES = Arrays.asList( //
      // & and $ are fine, but triple flats not allowed.
      // --- $
      Tones.mod12(Diatone.f, -2), // -08 04 F$ ! (0)
      Tones.mod12(Diatone.c, -2), // -07 11 C$ !
      Tones.mod12(Diatone.g, -2), // -13 05 G$ (0)
      Tones.mod12(Diatone.d, -2), // -12 00 D$
      Tones.mod12(Diatone.a, -2), // -11 07 A$
      Tones.mod12(Diatone.e, -2), // -10 02 E$
      Tones.mod12(Diatone.b, -2), // -09 09 B$
      // --- &
      Tones.mod12(Diatone.f, -1), // -08 04 F& ! (7)
      Tones.mod12(Diatone.c, -1), // -07 11 C& !
      Tones.mod12(Diatone.g, -1), // -06 06 G& [min for chromatic scale for type 0 bias 0]
      Tones.mod12(Diatone.d, -1), // -05 01 D&
      Tones.mod12(Diatone.a, -1), // -04 08 A&
      Tones.mod12(Diatone.e, -1), // -03 03 E&
      Tones.mod12(Diatone.b, -1), // -02 10 B&
      // ---
      Tones.mod12(Diatone.f, 0), // -01 05 F (14) [max for chromatic scale for type 0 bias 5]
      Tones.mod12(Diatone.c, 0), // 00 00 C (15 = middle)
      Tones.mod12(Diatone.g, 0), // 01 07 G
      Tones.mod12(Diatone.d, 0), // 02 02 D
      Tones.mod12(Diatone.a, 0), // 03 09 A
      Tones.mod12(Diatone.e, 0), // 04 04 E
      Tones.mod12(Diatone.b, 0), // 05 11 B [min for chromatic scale for type 0 bias 0]
      // --- #
      Tones.mod12(Diatone.f, 1), // 06 06 F#
      Tones.mod12(Diatone.c, 1), // 07 01 C#
      Tones.mod12(Diatone.g, 1), // 08 08 G#
      Tones.mod12(Diatone.d, 1), // 09 03 D#
      Tones.mod12(Diatone.a, 1), // 10 10 A# [max for chromatic scale for type 0 bias 5]
      Tones.mod12(Diatone.e, 1), // 11 05 E# !
      Tones.mod12(Diatone.b, 1), // 12 00 B# !
      // --- x
      Tones.mod12(Diatone.f, 2), // 13 07 Fx
      Tones.mod12(Diatone.c, 2), // 14 02 Cx
      Tones.mod12(Diatone.g, 2), // 15 09 Gx
      Tones.mod12(Diatone.d, 2), // 16 04 Dx
      Tones.mod12(Diatone.a, 2), // 17 11 Ax
      Tones.mod12(Diatone.e, 2), // 11 05 Ex !
      Tones.mod12(Diatone.b, 2) /// 12 00 Bx !
  // # and x are fine, but triple sharp not allowed.
  );
  // ---
  private static final Map<Integer, Tone> values = new HashMap<>();
  private static final Map<Tone, Integer> ordinals = new HashMap<>();
  private static final int middle = 15;
  static {
    TONES.forEach(myTone -> values.put(TONES.indexOf(myTone.getMod12()) - middle, myTone));
    TONES.forEach(myTone -> ordinals.put(myTone, TONES.indexOf(myTone.getMod12()) - middle));
    if (TONES.size() != new HashSet<>(TONES).size())
      new RuntimeException().printStackTrace();
  }

  static Map<Natur, Tone> subMap(int type, int length) {
    Map<Natur, Tone> myMap = new EnumMap<>(Natur.class);
    for (int index : new IntRange(length)) {
      Tone myTone = byOrdinal(type + index);
      myMap.put(Natur.fromPitch(myTone.pitch), myTone);
    }
    return myMap;
  }

  public static List<Tone> tones() {
    return TONES;
  }

  /** @param type
   * @return Tone.mod12(Diatone.fromIvory(4 * type), IntegerMath.floorDiv(type + 1, 7)); */
  public static Tone byOrdinal(int type) {
    return values.get(type);
  }

  /** @param myTone
   * @return 0 for c, 1 for g, -1 for f, ... */
  public static int ordinalOf(Tone myTone) {
    return ordinals.get(myTone.getMod12()); // tones.indexOf(myTone.getMod12()) - middle;
  }

  public static void demoPrint() {
    for (int index = -middle; index <= middle + 4; ++index) {
      Tone myTone = byOrdinal(index);
      System.out.println(index + " " + ordinalOf(myTone) + " " + byOrdinal(index) + " " + TONES.get(middle + index));
    }
  }
}
