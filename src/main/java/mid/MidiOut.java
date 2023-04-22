// code by jph
package mid;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Receiver;

/** audio is a singleton */
public enum MidiOut implements MidiDeviceFilter {
  INSTANCE;
  // ---
  @Override
  public boolean accept(Info info) {
    try {
      MidiDevice midiDevice = MidiSystem.getMidiDevice(info);
      return StaticHelper.hasReceiver(midiDevice);
    } catch (MidiUnavailableException midiUnavailableException) {
      midiUnavailableException.printStackTrace();
    }
    return false;
  }

  public static Receiver getReceiver(MidiDevice midiDevice) throws Exception {
    if (StaticHelper.hasReceiver(midiDevice)) {
      if (!midiDevice.isOpen())
        midiDevice.open();
      return midiDevice.getReceiver();
    }
    throw new Exception("device has no receiver");
  }
}
