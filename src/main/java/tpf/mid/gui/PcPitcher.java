// code by jph
package tpf.mid.gui;

import java.util.HashMap;
import java.util.Map;

import ch.alpine.sonata.enc.NativeNoteFormat;

/** converts key codes "qwe...[]\" and "123...0-=" into pitch
 * while "<" and ">" de-/increment octave */
public class PcPitcher {
  private static final Integer[] myInteger = new Integer[100]; // addressed using the ASCII code
  private static final Map<Integer, Character> pitch2char = new HashMap<>();

  private static void put(int myInt, String string) {
    int pitch = NativeNoteFormat.INSTANCE.parseNote(string + " 1").tone().pitch();
    myInteger[myInt] = pitch;
    pitch2char.put(pitch, (char) myInt);
  }

  static {
    put('1', "G#-1");
    put('Q', "A-1");
    put('2', "B&-1");
    put('W', "B-1");
    put('E', "C0");
    put('4', "C#0");
    put('R', "D0");
    put('5', "E&0");
    put('T', "E0");
    put('Y', "F0");
    put('7', "F#0");
    put('U', "G0");
    put('8', "G#0");
    put('I', "A0");
    put('9', "B&0");
    put('O', "B0");
    put('P', "C1");
    put('-', "C#1");
    put('[', "D1");
    put('=', "D#1");
    put(']', "E1");
    put('\\', "F1");
  }
  // ---
  private int octave = 0;
  final int min;
  final int max;

  /** in order to cover the keys of the Bosendorfer 290 Grand use:
   * 
   * @param octave_min = -4
   * @param octave_max = +3 */
  public PcPitcher(int octave_min, int octave_max) {
    min = octave_min;
    max = octave_max;
  }

  public Integer fromKeyCode(int myInt) {
    Integer pitch = myInt < myInteger.length ? myInteger[myInt] : null;
    return pitch == null ? null : pitch + octave * 12;
  }

  /** @param pitch
   * @return null if pitch is assigned a key, otherwise a Character instance */
  public Character getCharFrom(int pitch) {
    return pitch2char.get(pitch - octave * 12);
  }

  public boolean shiftKeyCode(int keyCode) {
    int octave_prev = octave;
    octave += (keyCode == 46 ? 1 : 0) - (keyCode == 44 ? 1 : 0);
    octave = Math.min(Math.max(min, octave), max);
    return octave != octave_prev;
  }
}
