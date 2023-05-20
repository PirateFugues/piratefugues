// code by jph
package tpf.plg.key;

import java.util.Map;

import eng.Note;
import eng.Torrent;
import sys.mat.FrequencyMap;
import tpf.eng.mus.Voice;

class VoiceStatistics {
  final Map<Integer, Long> map;

  VoiceStatistics(Voice voice) {
    map = FrequencyMap.unsortedLong( //
        voice.navigableMap.values().stream() //
            .flatMap(Torrent::noteStream).map(Note::pitch));
  }
}
