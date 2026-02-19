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
import ch.alpine.sonata.scr.VoiceBuffer;

/** joins adjacent notes if they have the same {@link Attributes} */
class MutualFlatten implements Consumer<Voice> {
  @Override
  public void accept(Voice voice) {
    Map<Attributes, VoiceBuffer> map = new HashMap<>();
    for (Entry<Integer, Torrent> entry : voice) {
      int ticks = entry.getKey();
      Torrent torrent = entry.getValue();
      // ---
      Attributes attributes = torrent.attributes;
      if (!map.containsKey(attributes))
        map.put(attributes, new VoiceBuffer());
      // ---
      VoiceBuffer voiceBuffer = map.get(attributes);
      for (Note note : torrent) {
        voiceBuffer.put(note, false, ticks);
        ticks += note.ticks();
      }
    }
    voice.navigableMap.clear();
    map.values().forEach(voiceBuffer -> voice.navigableMap.putAll(voiceBuffer.getVoice().navigableMap));
  }
}
