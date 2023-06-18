// code by jph
package tpf.plg.key;

import java.util.Map;

import eng.Note;
import eng.Torrent;
import eng.Voice;
import sys.mat.FrequencyMap;

class VoiceStatistics {
  final Map<Integer, Long> map;

  VoiceStatistics(Voice voice) {
    map = FrequencyMap.unsortedLong( //
        voice.navigableMap.values().stream() //
            .flatMap(Torrent::noteStream).map(Note::pitch));
  }
}
