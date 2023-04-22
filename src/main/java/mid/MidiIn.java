// code by jph
package mid;

import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Receiver;
import javax.sound.midi.Transmitter;

public enum MidiIn implements MidiDeviceFilter {
  INSTANCE;
  // ---
  @Override
  public boolean accept(Info info) {
    try {
      return StaticHelper.hasTransmitter(MidiSystem.getMidiDevice(info));
    } catch (MidiUnavailableException midiUnavailableException) {
      midiUnavailableException.printStackTrace();
    }
    return false;
  }

  private Transmitter singletonTransmitter = null;

  private Transmitter getNewTransmitter(MidiDevice midiDevice) throws Exception {
    resetTransmitter();
    // MidiDevice myMidiDevice = getMidiDevice();
    // if (myMidiDevice != null)
    if (StaticHelper.hasTransmitter(midiDevice)) {
      // technically this check is not proof that the device is really already in use
      // if (new FileBlock(MidiIn.class.getSimpleName()).isActive())
      // throw new Exception("midi transmitter is system static and already in use");
      if (!midiDevice.isOpen()) // first call returns false, once opened call always returns true
        midiDevice.open();
      singletonTransmitter = midiDevice.getTransmitter();
      Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
        @Override
        public void run() {
          System.out.println("ShutdownHook MidiIn getTransmitter");
          resetTransmitter();
        }
      }));
      return singletonTransmitter;
    }
    throw new Exception("device has no transmitter");
  }

  public void linkTransmitterWith(Transmitter transmitter, Receiver receiver) throws Exception {
    // Transmitter myTransmitter = getNewTransmitter();
    if (transmitter != singletonTransmitter)
      System.out.println("transmitter != singletonTransmitter");
    Receiver receiver2 = transmitter.getReceiver();
    if (Objects.nonNull(receiver2)) {
      System.out.println("[ YOU SHOULD NEVER SEE THIS ]");
      receiver2.close();
    }
    transmitter.setReceiver(receiver);
  }

  public void resetTransmitter() {
    if (singletonTransmitter != null) {
      Receiver receiver = singletonTransmitter.getReceiver();
      if (Objects.nonNull(receiver)) {
        System.out.println("myReceiver.close()");
        receiver.close();
      }
      singletonTransmitter.close();
      singletonTransmitter = null;
    }
  }
}
