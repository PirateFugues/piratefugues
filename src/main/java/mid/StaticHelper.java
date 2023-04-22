// code by jph
package mid;

import javax.sound.midi.MidiDevice;

enum StaticHelper {
  ;
  static boolean hasTransmitter(MidiDevice midiDevice) {
    int count = midiDevice.getMaxTransmitters();
    return count == -1 // -1 if an unlimited number is available
        || 0 < count;
  }

  static boolean hasReceiver(MidiDevice midiDevice) {
    int count = midiDevice.getMaxReceivers();
    return count == -1 // -1 if an unlimited number is available
        || 0 < count;
  }
}
