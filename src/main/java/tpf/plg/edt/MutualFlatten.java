// code by jph
package tpf.plg.edt;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

import tpf.eng.Note;
import tpf.eng.mus.Attributes;
import tpf.eng.mus.Voice;
import tpf.eng.mus.VoiceBuffer;
import tpf.syn.Torrent;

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
        ticks += note.getTicks();
      }
    }
    voice.navigableMap.clear();
    map.values().forEach(voiceBuffer -> voice.navigableMap.putAll(voiceBuffer.getVoice().navigableMap));
  }
}
