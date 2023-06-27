// code by jph
package usr.ana;

import java.io.File;
import java.util.Map.Entry;

import eng.Joint;
import eng.ScoreArray;
import eng.jnt.ScoreJoint;
import eng.jnt.ScoreJoint1;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mus.ScoreArrays2;
import tpf.gui.MeasureCounter;

class ScoreDifference {
  public ScoreDifference(Score scoreA, Score scoreB) {
    ScoreArray myScoreArrayA = ScoreArrays2.create(scoreA);
    ScoreArray myScoreArrayB = ScoreArrays2.create(scoreB);
    ScoreJoint myScoreJointA = new ScoreJoint1(myScoreArrayA, 0, myScoreArrayA.ticks());
    ScoreJoint myScoreJointB = new ScoreJoint1(myScoreArrayB, 0, myScoreArrayB.ticks());
    MeasureCounter myMeasureCounter = MeasureCounter.createFor(scoreA);
    for (Entry<Integer, Joint> myEntry : myScoreJointA.navigableMap.entrySet())
      if (myScoreJointB.navigableMap.containsKey(myEntry.getKey())) {
        Joint myJoint = myScoreJointB.navigableMap.get(myEntry.getKey());
        if (!myJoint.equals(myEntry.getValue())) {
          System.out.println(myMeasureCounter.locationString(myEntry.getKey()));
          System.out.println(" a) " + myEntry.getValue().getList());
          System.out.println(" b) " + myJoint.getList());
        }
      }
  }

  public static void main(String[] args) {
    Score myScoreA = ScoreIO.read(Tag.findByTitle("men35_1a"));
    Score myScoreB = ScoreIO.read(new File("men35_1a_mmedit.mxl"));
    new ScoreDifference(myScoreA, myScoreB);
  }
}
