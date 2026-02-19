// code by jph
package tpf.dat.cad;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.enc.utl.ScoreChords;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadText;
import ch.alpine.sonata.utl.Normalization;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreChordsExt;
import tpf.eng.mod.ScoreModel;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;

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
    Normalization.keySignature0(score);
    Theory theory = Theory.uniform;
    ScoreChords scoreChords = ScoreChords.ambience(theory);
    CoverageBundle coverageBundle = new CoverageBundle(ScoreChordsExt.updateCoverage(scoreChords, score));
    List<Entry<Integer, Triad>> entries = new ArrayList<>(coverageBundle.projectOnsets().entrySet());
    for (int count = size; count < entries.size(); ++count) {
      List<Entry<Integer, Triad>> sub = entries.subList(count - size, count);
      List<Triad> check = sub.stream().map(myEntry -> myEntry.getValue()).collect(Collectors.toList());
      if (check.equals(list)) {
        IntRange ticksRange = new IntRange(sub.get(0).getKey(), sub.get(size - 1).getKey());
        reportMatch(ScoreEntry.ticksMark(ticksRange.min()), "s", ticksRange);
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
