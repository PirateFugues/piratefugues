// code by jph
package usr.ana;

import java.io.File;
import java.util.Map.Entry;

import eng.Joint;
import eng.ScoreArray;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;
import tpf.gui.MeasureCounter;

class ScoreDifference {
  public ScoreDifference(Score myScoreA, Score myScoreB) {
    ScoreArray myScoreArrayA = ScoreArrays.create(myScoreA);
    ScoreArray myScoreArrayB = ScoreArrays.create(myScoreB);
    ScoreJoint myScoreJointA = new ScoreJoint1(myScoreArrayA, 0, myScoreArrayA.ticks());
    ScoreJoint myScoreJointB = new ScoreJoint1(myScoreArrayB, 0, myScoreArrayB.ticks());
    MeasureCounter myMeasureCounter = MeasureCounter.createFor(myScoreA);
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
