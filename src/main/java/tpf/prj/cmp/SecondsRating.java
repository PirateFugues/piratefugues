// code by jph
package tpf.prj.cmp;

import java.util.List;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.Scores;
import ch.alpine.sonata.utl.ScoreMerge;
import tpf.syn.Tower;
import tpf.utl.lin.Bridge;
import tpf.utl.lin.Bridges;
import tpf.utl.lin.IvoryProgression;

class SecondsRating extends AbstractRating {
  final ScoreArray myPrelude;
  Score mySubst;
  IvoryProgression ivoryProgression = new IvoryProgression();
  final int start;
  final ScoreArray myAppendix;

  SecondsRating(Tower tower) {
    super(tower);
    ivoryProgression.setDeltaIvoryList(IvoryProgression.sekunde_bi);
    ivoryProgression.setDeltaTicksList(tower.stackBuilder.scoreModel.myScore.division.getList());
    int measure = myScore.measure();
    int offset = tower.ticks_offset;
    start = Math.max(0, offset - myScore.division.modMeasure(offset) - 4 * measure);
    ScoreArray mySnapshot = tower.stackBuilder.scoreModel.snapshot.scoreArray;
    myPrelude = mySnapshot.extract(start, offset);
    int end = offset + tower.scoreArrayCopy.ticks();
    myAppendix = mySnapshot.extract(end, Math.min(mySnapshot.ticks(), end + measure));
    // ---
    Score myScore = tower.stackBuilder.scoreModel.myScore;
    mySubst = Scores.create(myScore.voices());
    mySubst.keySignature = myScore.keySignature;
    mySubst.division = myScore.division;
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    ScoreArray scoreArray = evaluationPack.scoreArray;
    ScoreArray concat = myPrelude.concat(scoreArray).concat(myAppendix); // ??? appears multiple times by now, so move outside of function
    concat.burned(); // only necessary when myPrelude is empty
    new ScoreMerge(concat).updateVoices(mySubst);
    ivoryProgression.update(mySubst); // range is slightly arbitrary
    int myInt = 0;
    for (Bridges bridges : ivoryProgression.myBridgesList) {
      for (List<Bridge> list : bridges.navigableMap.values()) {
        myInt += list.size(); // ??? not the final formula
      }
    }
    return myInt;
  }
}
