// code by jph
package tpf.prj.bas;

import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;

import tpf.eng.mus.Joint;
import tpf.eng.mus.Relation;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;
import tpf.prj.JointProjection;
import tpf.prj.ScoreImages;

public final class Order1DivBase extends DivisionBase {
  public static int static_offset = 1; // TODO possibly make configurable... ?

  @Override
  public void add(ScoreImages myScoreImages) {
    ScoreJoint myScoreJoint = ((JointProjection) Condition.Order1Div.getProjection()).project(myScoreImages);
    for (Entry<Integer, Joint> myEntry : myScoreJoint.navigableMap.entrySet()) {
      int division = myScoreImages.myScore.division.depthAt(myEntry.getKey());
      Joint myJoint = myEntry.getValue();
      int voice = myJoint.size();
      Map<Joint, Integer> myMap = getListJointMap(division, voice); // get map related to (division, voice)
      myMap.put(myJoint, myMap.containsKey(myJoint) ? myMap.get(myJoint) + 1 : 1);
    }
  }

  @Override
  public int getNumberOfPartitions() {
    return 3;
  }

  @Override
  int routeDivision(int division) {
    return Math.max(static_offset, division);
  }

  public static ScoreJoint project1Div(ScoreImages myScoreImages, int beg, int end) {
    ScoreJoint myScoreJoint = new ScoreJoint1(myScoreImages.scoreArray, beg, end);
    myScoreJoint.apply(Order1DivBase::reduceMod12Sort);
    return myScoreJoint;
  }

  public static Joint reduceMod12Sort(Stream<Relation> myStream) {
    return new Joint(myStream //
        .filter(Relation::nonNada) //
        .map(Relation::mod12) //
        .sorted());
  }

  /** helper function
   * 
   * @param myJoint
   * @return */
  public static Joint reduceMod12SortJoint(Joint myJoint) {
    return reduceMod12Sort(myJoint.stream());
  }
}
