// code by jph
package mid;

import javax.sound.midi.MidiDevice.Info;

public interface MidiDeviceFilter {
  /** @param info
   * @return */
  boolean accept(Info info);
}
