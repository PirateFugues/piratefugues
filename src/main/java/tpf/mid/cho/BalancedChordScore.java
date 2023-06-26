// code by jph
package tpf.mid.cho;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.itp.BSplineBasis;
import eng.Natur;
import eng.Torrent;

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
    amplification = BSplineBasis.of(order).apply(RealScalar.ZERO).reciprocal().number().doubleValue();
  }

  private double eval(int pitch) {
    return BSplineBasis.of(order).apply(RealScalar.of((pitch - pitch_mean) * spread)).number().doubleValue() * amplification;
  }

  @Override
  public void put(int ticks, int duration, Set<Natur> set, int velocity) {
    List<Torrent> list = new LinkedList<>();
    System.out.println("pitch_mean=" + pitch_mean);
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
