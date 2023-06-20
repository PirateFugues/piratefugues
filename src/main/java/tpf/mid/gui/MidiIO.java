// code by jph
package tpf.mid.gui;

import java.util.Objects;
import java.util.function.Predicate;

import javax.sound.midi.MidiDevice.Info;

import mid.MidiDevices;
import mid.io.put.MidiPutPredicate;
import tpf.Local;
import tpf.Manager;

public enum MidiIO {
  INSTANCE;

  // ---
  // FIXME TPF cannot be here ! bad design depends on tpf specific
  // ObjProp: 2 strings
  private Manager manager = Local.getInstance().getUserManager(getClass());
  public final MidiDeviceInfoAutoCloseable midiDeviceInfoAutoCloseable_O = new MidiDeviceInfoAutoCloseable();
  public final MidiDeviceInfoAutoCloseable midiDeviceInfoAutoCloseable_I = new MidiDeviceInfoAutoCloseable();

  private MidiIO() {
    String string = manager.getString("MidiOut", "");
    System.out.println("MidiOut=" + string);
    MidiDevices.getList(MidiPutPredicate.INSTANCE, MidiMenu.DEVICES_LIMIT).stream() //
        .filter(createPredicate(string)) //
        .findFirst() //
        .ifPresent(midiDeviceInfoAutoCloseable_O::switchInfo);
    // ---
    {
      // TODO TPF midiIn not yet available
      // MidiIn.instance.getMidiDeviceInfoCompact().stream() //
      // .filter(createPredicate(myManager.getString("MidiIn", ""))) //
      // .findFirst() //
      // .ifPresent(myMidiDeviceInfoAutoCloseable_I::switchMidiDeviceInfo);
    }
  }

  static Predicate<Info> createPredicate(String string) {
    return info -> info.toString().trim().equalsIgnoreCase(string);
  }

  public void setMidiOut(Info info) {
    midiDeviceInfoAutoCloseable_O.switchInfo(info);
    manager.setProperty("MidiOut", Objects.isNull(info) ? "" : info.toString());
    manager.manifest();
  }

  public void setMidiIn(Info info) {
    midiDeviceInfoAutoCloseable_I.switchInfo(info);
    manager.setProperty("MidiIn", Objects.isNull(info) ? "" : info.toString());
    manager.manifest();
  }
}
