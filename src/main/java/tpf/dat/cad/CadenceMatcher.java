// code by jph
package tpf.dat.cad;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import tpf.dat.Tag;
import tpf.eng.Triad;
import tpf.eng.hrm.CoverageBundle;
import tpf.eng.hrm.ScoreChords;
import tpf.eng.hrm.Theory;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.tri.TriadText;
import tpf.gui.TicksRange;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;
import tpf.utl.Normalization;

/** only sequence matters, not location in division */
public class CadenceMatcher extends ItemMatcher {
  final List<Triad> list;
  final int size;

  /** @param list of string such as ["I", "IV6", "V"] */
  public CadenceMatcher(final List<Triad> list) {
    this.list = list;
    size = list.size();
  }

  @Override
  public void protected_visit(Tag tag, Score score) {
    // Score myScore = ScoreIO.read(myTag);
    Normalization.keySignature0(score);
    Theory theory = Theory.uniform; // getChromaticTheory(myScore.myKeySignature);
    CoverageBundle coverageBundle = new CoverageBundle(ScoreChords.ambience(theory).updateCoverage(score));
    List<Entry<Integer, Triad>> entries = new ArrayList<>(coverageBundle.projectOnsets().entrySet());
    for (int count = size; count < entries.size(); ++count) {
      List<Entry<Integer, Triad>> sub = entries.subList(count - size, count);
      List<Triad> check = sub.stream().map(myEntry -> myEntry.getValue()).collect(Collectors.toList());
      if (check.equals(list)) {
        TicksRange ticksRange = new TicksRange(sub.get(0).getKey(), sub.get(size - 1).getKey());
        reportMatch(ScoreEntry.ticksMark(ticksRange.min), "s", ticksRange);
      }
    }
  }

  @Override
  protected String protected_getTitle() {
    return list.toString();
  }

  @Override
  public Plugin style(ScoreModel scoreModel, MatchItem matchItem) {
    scoreModel.cadenceModel.triadText = TriadText.CHROMATIC;
    return super.style(scoreModel, matchItem);
  }
}
