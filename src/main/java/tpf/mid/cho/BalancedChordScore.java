// code by jph
package tpf.mid.cho;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import eng.Natur;
import eng.Torrent;
import sys.mat.BasisSpline;

public class BalancedChordScore extends ChordScore {
  static final double spread = 1 / 12.;
  // ---
  final int order;
  final double amplification;

  /** @param order of sophistication
   * @param channel */
  public BalancedChordScore(int order, int channel) {
    super(channel);
    this.order = order;
    amplification = 1 / BasisSpline.of[order].at(0);
  }

  private double eval(int pitch) {
    return BasisSpline.of[order].at((pitch - pitch_mean) * spread) * amplification;
  }

  @Override
  public void put(int ticks, int duration, Set<Natur> set, int velocity) {
    List<Torrent> list = new LinkedList<>();
    for (Natur natur : set) {
      int mod = Math.floorMod(natur.ordinal() - pitch_mean, 12);
      for (int d = -order - 1; d <= order; ++d) { // this is not optimized
        int pitch = pitch_mean + mod + 12 * d;
        double weight = eval(pitch);
        add(list, pitch, duration, weight * velocity);
      }
    }
    append(list, ticks, duration);
  }
}
