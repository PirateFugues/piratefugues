// code by jph
package tpf.mid.gui;

import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;

// TODO TPF bad design! since null may be used in getMidiDevice!
public class MidiDeviceInfoAutoCloseable implements AutoCloseable {
  private Info info = null;

  public final void switchInfo(Info info) {
    try {
      close();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    this.info = info;
  }

  public Info getMidiDeviceInfo() {
    return info;
  }

  public MidiDevice getMidiDevice() throws MidiUnavailableException {
    return MidiSystem.getMidiDevice(info);
  }

  public boolean isAvailable() {
    return Objects.nonNull(info);
  }

  @Override
  public void close() throws Exception {
    if (Objects.nonNull(info)) {
      getMidiDevice().close();
      info = null;
    }
  }
}
