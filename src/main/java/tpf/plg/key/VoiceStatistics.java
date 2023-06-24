// code by jph
package tpf.plg.key;

import java.util.Map;

import ch.alpine.tensor.red.Tally;
import eng.Note;
import eng.Torrent;
import eng.Voice;

class VoiceStatistics {
  final Map<Integer, Long> map;

  VoiceStatistics(Voice voice) {
    map = Tally.of( //
        voice.navigableMap.values().stream() //
            .flatMap(Torrent::noteStream).map(Note::pitch));
  }
}
