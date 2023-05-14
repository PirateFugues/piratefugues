// code by jph
package tpf.mid;

import tpf.gui.GlobalSwitch;

/** represents MIDI channel for voice
 * native ordinals are 0, 1, ..., 15
 * 
 * in string representation ordinal offset can be 0 for midi native, or 1 for human view */
public enum MidiChannel {
  ch0, //
  ch1, //
  ch2, //
  ch3, //
  ch4, //
  ch5, //
  ch6, //
  ch7, //
  ch8, //
  ch9, //
  cha, //
  chb, //
  chc, //
  chd, //
  che, //
  chf, //
  ;

  // ---
  private static MidiChannel fromOrdinal(int ordinal) {
    return values()[ordinal];
  }

  /** @param ordinal
   * @return channel of ordinal if valid, else channel 0 */
  public static MidiChannel fromOrdinalSafe(int ordinal) {
    return fromOrdinal(0 <= ordinal && ordinal < 16 ? ordinal : 0);
  }

  @Override
  public String toString() {
    boolean isOffset = GlobalSwitch.firstChannelOne.isSelected();
    return Integer.toString(ordinal() + (isOffset ? 1 : 0));
  }
}
