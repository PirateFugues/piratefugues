// code by jph
package tpf.eng.tri;

import eng.Triad;
import eng.TriadFormat;

/** native storage format of chords in scores */
public final class IntrinsicFormat extends TriadFormat {
  public static final TriadFormat ABSOLUTE = new IntrinsicFormat();

  private IntrinsicFormat() {
    for (Triad triad : Triad.values())
      put(triad, triad.toString());
  }
}
