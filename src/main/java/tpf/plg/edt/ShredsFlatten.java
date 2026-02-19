// code by jph
package tpf.plg.edt;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;

/** each {@link Note} is installed in a separate {@link Torrent} with {@link Attributes} linked to the instance of the previous torrent */
public class ShredsFlatten implements Consumer<Voice> {
  @Override
  public void accept(Voice voice) {
    shred(voice);
  }

  public static void shred(Voice voice) {
    Map<Integer, Torrent> map = new HashMap<>();
    for (Entry<Integer, Torrent> entry : voice.navigableMap.entrySet()) {
      int ticks = entry.getKey();
      final Attributes attributes = entry.getValue().attributes;
      for (Note note : entry.getValue()) {
        Torrent torrent = new Torrent(attributes);
        torrent.list.add(note);
        map.put(ticks, torrent);
        ticks += note.ticks();
      }
    }
    voice.navigableMap.clear();
    voice.navigableMap.putAll(map);
  }
}
