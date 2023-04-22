// code by jph
package tpf.prj;

import tpf.eng.mus.Pitch;

/** pitch of hits shall decrease as voices increase
 * does not depend on myTicks */
public class CrossingProjection extends PitchRangeProjection {
  @Override
  public char getChar() {
    return 'x';
  }

  @Override
  boolean requireTest(Pitch pitch) {
    return pitch.isHits();
  }

  @Override
  int getTreshold() {
    return projectionAttributes.crossing_threshold;
  }
}
