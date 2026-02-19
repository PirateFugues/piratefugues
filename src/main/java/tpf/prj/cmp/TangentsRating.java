// code by jph
package tpf.prj.cmp;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import tpf.eng.mod.ScoreModel;
import tpf.syn.Tower;
import tpf.syn.tan.TangentsBundle;

public class TangentsRating extends AbstractRating {
  final ScoreModel scoreModel;
  final ScoreArray myPrelude;
  Score myClone;
  TangentsBundle tangentsBundle;

  TangentsRating(Tower tower) {
    super(tower);
    scoreModel = tower.stackBuilder.scoreModel;
    int measure = myScore.measure();
    int offset = tower.ticks_offset;
    int start = Math.max(0, offset - myScore.division.modMeasure(offset) - measure);
    // int into = Math.min(myScore.measure() + myScore.myDivision.modusOf(myTower.ticks_offset), myTower.ticks_offset);
    myPrelude = scoreModel.snapshot.scoreArray.extract(start, tower.ticks_offset);
    tangentsBundle = new TangentsBundle();
    myClone = new Score();
    myClone.keySignature = myScore.keySignature;
    myClone.division = myScore.division;
    for (@SuppressWarnings("unused")
    Voice myVoice : myScore.voices)
      myClone.voices.add(new Voice());
  }

  @Override
  int evaluate(EvaluationPack evaluationPack) {
    // ScoreArray myScoreArray = myEvaluationPack.myScoreArray;
    // ??? computation is not optimal, but wait for better data structure
    int myInt = 0;
    // ScoreArray myConcat = myPrelude.concat(myScoreArray);
    // myConcat.burned(); // only necessary when myPrelude is empty
    // myConcat.updateVoices(myClone); // clears previous content
    // for (Transit myTransit : new Tangents(myClone, myScoreModel.tangentsDepth).myMap.keySet()) {
    // SortedSet<ScoreEntry> mySortedSet = myTangents.myMap.get(myTransit); // comment to understand if this is global, or score dependent
    // if (mySortedSet != null)
    // myInt += mySortedSet.size();
    // }
    return myInt;
  }
}
