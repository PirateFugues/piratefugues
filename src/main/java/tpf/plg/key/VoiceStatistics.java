// code by jph
package tpf.plg.key;

import java.util.Map;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.tensor.red.Tally;

class VoiceStatistics {
  final Map<Integer, Long> map;

  VoiceStatistics(Voice voice) {
    map = Tally.of( //
        voice.navigableMap.values().stream() //
            .flatMap(Torrent::noteStream) //
            .map(Note::tone) //
            .map(Tone::pitch));
  }
}
