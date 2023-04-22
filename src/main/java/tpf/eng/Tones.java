// code by jph
package tpf.eng;

public enum Tones {
  ;
  /** @param string is trimmed, i.e. of the form "g#-2", or "G#-2"
   * @param ticks
   * @return */
  public static Tone from(String string) { // throws Exception if conversion fails
    int index = 0;
    int alter = 0;
    string = string.toLowerCase();
    boolean status = true;
    while (status)
      switch (string.charAt(++index)) {
      case '$': // $ native
        alter -= 2;
        break;
      case 'f': // f musedata
      case '&': // & native/guido
        --alter;
        break;
      case '#': // # musedata/guido
        ++alter;
        break;
      case 'x': // x native
        // case 'X': // as seen as ChromaticAscii!
        alter += 2;
        break;
      default:
        status = false;
        break;
      }
    return Tone.from(Integer.parseInt(string.substring(index)) * 7 + //
        Diatone.valueOf(Character.toString(string.charAt(0))).ordinal(), //
        alter);
  }

  /** @param diatone
   * @param alter
   * @return instance/representative with 0 <= pitch < 12 */
  public static Tone mod12(Diatone diatone, int alter) {
    int pitch = Math.floorMod(diatone.white() + alter, 12);
    return Tone.from(Ivory.fromWhite(pitch - alter).ivory(), alter);
  }
}
