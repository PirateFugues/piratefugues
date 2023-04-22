// code by jph
package mid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;

public enum MidiDevices {
  ;
  public static List<Info> getList(MidiDeviceFilter midiDeviceFilter, int limit) {
    List<Info> list = new ArrayList<>();
    Map<String, Integer> map = new HashMap<>();
    for (Info info : MidiSystem.getMidiDeviceInfo()) {
      String string = info.toString();
      int index = string.indexOf('[');
      if (0 < index)
        string = string.substring(0, index);
      if (!map.containsKey(string) || map.get(string) < limit)
        if (midiDeviceFilter.accept(info)) {
          map.put(string, map.containsKey(string) ? map.get(string) + 1 : 1);
          list.add(info);
        }
    }
    return list;
  }
}
