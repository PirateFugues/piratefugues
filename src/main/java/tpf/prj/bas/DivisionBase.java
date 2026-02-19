// code by jph
package tpf.prj.bas;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.stream.Stream;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.jnt.JointDecomposition;
import sys.dat.TwoLists;
import sys.mat.IntRange;

/** only super class is {@link Order1DivBase} */
abstract class DivisionBase implements ProjectionBase {
  /** maps division (0 = measure, 1 = measure/2, (or 1 = measure/3,) etc.) to [map of available joints to number of occurrence] */
  // used to be private
  final NavigableMap<DivTuple, Map<Joint, Integer>> myDivisionList = new TreeMap<>(); // TODO TPF rename

  /** @param division_in
   * @param voice exact number of voices of joint
   * @return */
  public final Map<Joint, Integer> getListJointMap(int division_in, int voice) {
    int division = routeDivision(division_in);
    DivTuple myDivTuple = new DivTuple(division, voice);
    if (!myDivisionList.containsKey(myDivTuple))
      myDivisionList.put(myDivTuple, new HashMap<>());
    return myDivisionList.get(myDivTuple);
  }

  private final Stream<Entry<Joint, Integer>> getJointStreamFor(int division_in, IntRange myIntRange) {
    int division = routeDivision(division_in);
    return myDivisionList.subMap( //
        new DivTuple(division, myIntRange.min()), //
        new DivTuple(division, myIntRange.max())) //
        .values() //
        .stream() //
        .flatMap(myMap -> myMap.entrySet().stream());
  }

  /** @param division
   * @param myIntRange range of voices of suggestions
   * @param mySub
   * @return */
  public Stream<Joint> superStream(int division, IntRange myIntRange, Joint mySub) {
    return getJointStreamFor(division, myIntRange) //
        .map(myEntry -> myEntry.getKey()) //
        .filter(myJoint -> TwoLists.areSortedSublists(mySub.getList(), myJoint.getList()));
  }

  /** @param division
   * @param myIntRange
   * @param mySub reduceMod12SortJoint
   * @return */
  public boolean isContained(int division, IntRange myIntRange, Joint mySub) {
    return superStream(division, myIntRange, mySub) //
        .findAny() //
        .isPresent();
  }

  public Stream<Joint> superStreamRinging(int division, IntRange myIntRange, JointDecomposition myJointDecomposition) {
    return getJointStreamFor(division, myIntRange) //
        .map(myEntry -> myEntry.getKey()) //
        // .flatMap(myJoint -> fold(myJoint, myCollection)) //
        // .distinct() //
        .filter(myJoint -> myJointDecomposition.isSubsetOf(new JointDecomposition(myJoint, true))); //
  }

  public abstract int getNumberOfPartitions();

  abstract int routeDivision(int division);

  // ---
  public final void print() {
    StringBuilder myStringBuilder = new StringBuilder();
    for (Entry<DivTuple, Map<Joint, Integer>> myEntry : myDivisionList.entrySet()) {
      DivTuple myDivTuple = myEntry.getKey();
      myStringBuilder.append(myDivTuple + " -> " + myEntry.getValue().size() + "\n");
    }
    System.out.println(myStringBuilder);
  }
}
