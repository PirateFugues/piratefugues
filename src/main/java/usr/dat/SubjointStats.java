// code by jph
package usr.dat;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

import sys.mat.IntRange;
import sys.mat.Ratio;
import tpf.dat.Canon;
import tpf.eng.KeyMode;
import tpf.eng.Natur;
import tpf.eng.mus.Joint;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;
import usr.dat.sum.CanonConstants;

class JointStats {
  final int contained;

  JointStats(int contained) {
    this.contained = contained;
  }

  boolean isComplete(int voices) {
    return contained == voices;
  }
}

public class SubjointStats {
  Map<Joint, JointStats> myMap = new HashMap<>();

  public SubjointStats() {
  }

  void add(Joint myJoint) {
    if (myMap.containsKey(myJoint)) {
      System.out.println("duplicate !?");
      return;
    }
    int voices = myJoint.size();
    if (voices < 2) {
      myMap.put(myJoint, new JointStats(voices));
    } else {
      int contained = 0;
      for (int index : new IntRange(voices)) {
        Joint myTrunc = myJoint.drop(index);
        contained += myMap.containsKey(myTrunc) ? 1 : 0;
      }
      myMap.put(myJoint, new JointStats(contained));
    }
  }

  public static void main(String[] args) {
    Canon myCanon = Canon.load(CanonConstants.BenchmarkBach);
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.c), myCanon.musedataSet); // false
    // ---
    SubjointStats mySubjointStats = new SubjointStats();
    Order1DivBase myOrder1DivBase = Conditioner.getInstance().getOrder1DivBase();
    int division = 2;
    for (int voices : new IntRange(1, 4 + 1))
      for (Joint myJoint : myOrder1DivBase.getListJointMap(division, voices).keySet()) {
        mySubjointStats.add(myJoint);
      }
    // ---
    for (int voices : new IntRange(3, 5)) {
      Ratio myRatio = new Ratio();
      for (Joint myJoint : myOrder1DivBase.getListJointMap(division, voices).keySet()) {
        myRatio.num += mySubjointStats.myMap.get(myJoint).isComplete(myJoint.size()) ? 1 : 0;
        ++myRatio.den;
      }
      System.out.println(voices + " " + myRatio);
    }
  }
}
