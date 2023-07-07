// code by jph
package tpf.eng.mod;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import eng.Relation;
import eng.mid.MidiLive;
import mid.Midi;

public class PlaybackModel {
  // not record, since no identification/equality is desired
  private static class PitchPlayback {
    final int pitch;
    final int channel;

    PitchPlayback(int pitch, int channel) { // in order to remember which channel the pitch was played
      this.pitch = pitch;
      this.channel = channel;
    }
  }

  public int playLive_index = -1;
  private final Set<PitchPlayback> copyOnWriteArraySet = new CopyOnWriteArraySet<>();

  public int playLive(int pitch, int velocity, int channel) {
    MidiLive.play( //
        Relation.live(pitch), //
        velocity, //
        channel);
    copyOnWriteArraySet.add(new PitchPlayback(pitch, channel));
    return ++playLive_index;
  }

  // TODO TPF API and implementation not good, should be exact
  public void restoreSilence() {
    for (PitchPlayback pitchPlayback : copyOnWriteArraySet)
      MidiLive.play( //
          Relation.kill(pitchPlayback.pitch), //
          Midi.NOTEOFF_VELOCITY_DEFAULT, //
          pitchPlayback.channel);
    copyOnWriteArraySet.clear();
  }
}
