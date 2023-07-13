package tpf.cfg;

import java.util.List;
import java.util.function.Predicate;

import javax.sound.midi.MidiDevice.Info;

import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import mid.MidiDevices;
import mid.get.MidiGetPredicate;
import mid.put.MidiPutPredicate;
import tpf.mid.gui.MidiMenu;

@ReflectionMarker
public class MidiDevSelection {
  private final boolean isPut;
  @FieldSelectionCallback("names")
  public String name = "";
  public Boolean regex = false;

  public MidiDevSelection(boolean isMidiInput) {
    this.isPut = isMidiInput;
  }

  public Predicate<Info> getPredicate() {
    return regex //
        ? info -> info.getName().matches(name)
        : info -> info.getName().equals(name);
  }

  public List<String> names() {
    return MidiDevices.getList(isPut //
        ? MidiPutPredicate.INSTANCE
        : MidiGetPredicate.INSTANCE, MidiMenu.DEVICES_LIMIT).stream().map(Info::getName).toList();
  }
}
