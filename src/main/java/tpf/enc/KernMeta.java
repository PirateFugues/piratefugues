// code by jph
package tpf.enc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.Scalars;
import eng.Diatone;
import eng.Note;
import eng.Tone;
import sys.mat.IntRange;

public class KernMeta {
  static final Pattern PATTERN_NOTE = Pattern.compile("\\d+\\.*[A-Ga-g]+#*-*q*");
  static final Pattern PATTERN_REST = Pattern.compile("\\d+\\.*r");
  static final Pattern PATTERN_DIGIT = Pattern.compile("\\d+");
  static final Pattern PATTERN_MATCH = Pattern.compile("[A-Ga-g]+");

  static boolean containsNote(String string) {
    Matcher matcher = PATTERN_NOTE.matcher(string);
    return matcher.find() //
        && !matcher.group().endsWith("q");
  }

  static boolean containsRest(String string) {
    Matcher matcher = PATTERN_REST.matcher(string);
    return matcher.find();
  }

  /** @param string has the form "24..aaa##"
   * @param basis
   * @return Note */
  static Note parseNote(final String string, int basis) throws Exception {
    int[] occur = new int[128];
    for (char chr : string.toCharArray())
      ++occur[chr];
    if (0 < occur['q'])
      throw new RuntimeException("grace note not permitted in final score");
    // ---
    Matcher matcher = PATTERN_MATCH.matcher(string);
    matcher.find();
    String matchString = matcher.group();
    String myFirst = matchString.substring(0, 1);
    String myLower = myFirst.toLowerCase();
    boolean status = myFirst.equals(myLower); // lower case means higher pitch
    int octave = matchString.length() * (status ? 1 : -1) + (status ? -1 : 0);
    // TODO TPF computation redundant to Tones
    return new Note(Tone.from(Diatone.valueOf(myLower).ordinal() + octave * 7, occur['#'] - occur['-']), getTicks(string, basis));
  }

  static int getTicks(String string, int basis) throws Exception {
    int[] occur = new int[128];
    for (char chr : string.toCharArray())
      ++occur[chr];
    Matcher matcher = PATTERN_DIGIT.matcher(string);
    matcher.find();
    int den = Integer.parseInt(matcher.group());
    int ticks;
    if (den == 0)
      ticks = 2 * basis; // basis / den;
    else
      // IntegerMath.divideExact(basis, den); // basis / den;
      ticks = Scalars.intValueExact(RationalScalar.of(basis, den));
    // if (basis % den != 0)
    // throw new Exception("lcm wrong");
    int incr = ticks;
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(occur['.'])) {
      if (incr % 2 != 0)
        throw new RuntimeException("lcm wrong when dotting duration");
      incr /= 2;
      ticks += incr;
    }
    return ticks;
  }
}
