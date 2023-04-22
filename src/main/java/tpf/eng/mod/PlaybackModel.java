// code by jph
package tpf.eng.mod;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import mid.Midi;
import tpf.eng.mus.Relation;
import tpf.mid.MidiLive;

class PitchPlayback { // in order to remember which channel the pitch was played
  final int pitch;
  final int transpose;
  final int channel;

  public PitchPlayback(int pitch, int transpose, int channel) {
    this.pitch = pitch;
    this.transpose = transpose;
    this.channel = channel;
  }
}

public abstract class PlaybackModel {
  public int playLive_index = -1;
  private final Set<PitchPlayback> copyOnWriteArraySet = new CopyOnWriteArraySet<>();

  public int playLive(int pitch, int velocity, int channel) {
    int transpose = getTranspose();
    MidiLive.play( //
        Relation.live(pitch), //
        transpose, //
        velocity, //
        channel);
    copyOnWriteArraySet.add(new PitchPlayback(pitch, transpose, channel));
    return ++playLive_index;
  }

  public void restoreSilence() {
    for (PitchPlayback pitchPlayback : copyOnWriteArraySet)
      MidiLive.play( //
          Relation.kill(pitchPlayback.pitch), //
          pitchPlayback.transpose, //
          Midi.NOTEOFF_VELOCITY_DEFAULT, //
          pitchPlayback.channel);
    copyOnWriteArraySet.clear();
  }

  public abstract int getTranspose();
}
