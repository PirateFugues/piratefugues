// code by jph
package tpf.prj.cmp;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import tpf.eng.mod.ScoreModel;
import tpf.syn.Tower;

/** so far the duplicate creation of EvaluationPack is still faster
 * than creating a List<EvaluationPack> in advance to avoid duplicate computation
 * 
 * /abort@32000/revert
 * rating time 4.26
 * step back
 * /abort@32000/revert
 * rating time 2.61
 * step back
 * 
 * with precomp:
 * 
 * /abort@32001/revert
 * rating time 6.45
 * step back
 * /abort@32001/revert
 * rating time 3.35
 * step back
 * /abort@32001/revert
 * rating time 3.14
 * step back */
public class EvaluationPack {
  final ScoreArray scoreArray;
  final ScoreImages scoreImages;
  final ScoreJoint scoreJoint1;

  // final int start;
  // final ScoreArray myPrelude;
  public EvaluationPack(ScoreArray scoreArray, Tower tower) {
    this.scoreArray = scoreArray;
    ScoreModel scoreModel = tower.stackBuilder.scoreModel;
    Score score = scoreModel.myScore;
    scoreImages = ScoreImages.create(score, scoreArray, tower.ticks_offset);
    {
      // int measure = myScore.measure();
      // int offset = myTower.ticks_offset;
      // start = Math.max(0, offset - myScore.myDivision.modusOf(offset) - measure);
      // ScoreArray mySnapshot = myTower.myStackBuilder.myScoreModel.mySnapshot.myScoreArray;
      // myPrelude = mySnapshot.extract(start, offset);
      // .concat(myScoreArray)
    }
    scoreJoint1 = new ScoreJoint1(scoreArray, 0, scoreArray.ticks()); // ??? this is done too many times!
  }
}
