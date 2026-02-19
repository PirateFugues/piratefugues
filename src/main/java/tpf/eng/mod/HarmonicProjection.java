// code by jph
package tpf.eng.mod;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.hrm.HarmonicSequence;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.Triad;

public class HarmonicProjection extends AdjacencyProjection { // TODO TPF only used in CadenceSheaf
  public List<HarmonicSequence> list = new LinkedList<>();
  private HarmonicSequence harmonicSequence = null;

  // final TriadFormat myTriadFormat;
  public HarmonicProjection(CoverageBundle coverageBundle) {
    run(coverageBundle);
  }

  @Override
  public void add(int ticks, Chord chord) {
    if (harmonicSequence == null) {
      harmonicSequence = new HarmonicSequence();
      list.add(harmonicSequence);
    }
    harmonicSequence.add(chord.triad());
  }

  @Override
  public void separator(int last, int ticks) {
    harmonicSequence = null;
  }

  public List<List<Triad>> fromTo(Triad myBeg, Triad myEnd, int maxLength) {
    List<List<Triad>> collection = new LinkedList<>();
    for (HarmonicSequence harmonicSequence : list)
      collection.addAll(harmonicSequence.fromTo(myBeg, myEnd, maxLength));
    return collection;
  }
}
