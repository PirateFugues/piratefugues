// code by jph
package tpf.eng;

import java.util.StringTokenizer;

import eng.Tone;

public enum Notes {
  ;
  /** @param string of type " C#-2 12 "
   * @return */
  public static Note create(String string) {
    StringTokenizer stringTokenizer = new StringTokenizer(string);
    return create(stringTokenizer.nextToken(), Integer.parseInt(stringTokenizer.nextToken()));
  }

  /** @param string should be trimmed, i.e. of the form "C#-2"
   * @param ticks
   * @return */
  public static Note create(String string, int ticks) { // input example: "C#-2", 12
    return new Note(Tone.from(string), ticks);
  }
}
