// code by jph
package tpf.syn.bld;

import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.ScoreEntry;

public class Seed {
  public final ScoreEntry scoreEntry;
  public int pitch;
  public int pitch_width;
  public int ordinal;

  public Seed(int voice, int ticks, int pitch, int width) {
    scoreEntry = new ScoreEntry(ticks, voice);
    this.pitch = pitch;
    this.pitch_width = width;
  }

  public PitchRange getPitchRange() {
    return new PitchRange(pitch - pitch_width, pitch + pitch_width + 1);
  }
}
