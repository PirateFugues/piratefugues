// code by jph
package tpf.plg.key;

import java.util.Map;

import sys.mat.FrequencyMap;
import tpf.eng.Note;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

class VoiceStatistics {
  final Map<Integer, Long> map;

  VoiceStatistics(Voice voice) {
    map = FrequencyMap.unsortedLong( //
        voice.navigableMap.values().stream() //
            .flatMap(Torrent::noteStream).map(Note::pitch));
  }
}
