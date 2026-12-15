// code by jph
package tpf.eng.mod;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import ch.alpine.bridge.midi.Midi;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.mid.MidiLive;
import tpf.cfg.TpfLocal;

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
    new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play( //
        Relation.live(pitch), //
        velocity, //
        channel);
    copyOnWriteArraySet.add(new PitchPlayback(pitch, channel));
    return ++playLive_index;
  }

  // TODO API and implementation not good, should be exact
  public void restoreSilence() {
    for (PitchPlayback pitchPlayback : copyOnWriteArraySet)
      new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play( //
          Relation.kill(pitchPlayback.pitch), //
          Midi.NOTEOFF_VELOCITY_DEFAULT, //
          pitchPlayback.channel);
    copyOnWriteArraySet.clear();
  }
}
