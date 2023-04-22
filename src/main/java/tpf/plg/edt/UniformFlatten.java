// code by jph
package tpf.plg.edt;

import java.util.Map.Entry;
import java.util.function.Consumer;

import tpf.eng.Note;
import tpf.eng.mus.Voice;
import tpf.eng.mus.VoiceBuffer;
import tpf.syn.Torrent;

public class UniformFlatten implements Consumer<Voice> {
  @Override
  public void accept(Voice voice) {
    applyTo(voice);
  }

  public static Voice of(Voice voice) {
    VoiceBuffer voiceBuffer = new VoiceBuffer();
    for (Entry<Integer, Torrent> entry : voice.navigableMap.entrySet()) {
      int ticks = entry.getKey();
      for (Note note : entry.getValue()) {
        voiceBuffer.put(note, false, ticks);
        ticks += note.getTicks();
      }
    }
    return voiceBuffer.getVoice(); // clef ? etc.
  }

  public static void applyTo(Voice voice) {
    Voice myTemp = of(voice);
    voice.navigableMap.clear();
    voice.navigableMap.putAll(myTemp.navigableMap);
  }
}
