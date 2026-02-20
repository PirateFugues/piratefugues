// code by jph
package usr.dat;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Stream;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.Joint;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Relation;
import sys.mat.IntRange;
import tpf.cfg.ExportStatic;
import tpf.dat.Musedata;
import tpf.dat.can.Canon;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.Order1DivBase;
import usr.dat.sum.CanonConstants;

// TODO TPF incomplete
public class JointCompleteness {
  List<Set<Joint>> myList = new ArrayList<>();

  public JointCompleteness(int division) {
    Order1DivBase myOrder1DivBase = Conditioner.getInstance().getOrder1DivBase();
    {
      Set<Joint> mySet = new HashSet<>();
      myList.add(mySet);
      mySet.add(Joint.empty());
    }
    for (final int voices : new IntRange(1, 6)) {
      Map<Joint, Integer> myMap = myOrder1DivBase.getListJointMap(division, voices);
      int count = 0;
      Set<Joint> mySet = new HashSet<>();
      switch (voices) {
      case 1:
        for (int pitch : IntRange.positive(12)) {
          Joint myJoint = new Joint(Stream.of(Relation.hold(pitch)));
          mySet.add(myJoint);
        }
        break;
      case 2:
        for (int pitch : IntRange.positive(12))
          for (int secon : IntRange.positive(12)) {
            Joint myJoint = new Joint(Stream.of(Relation.hold(pitch), Relation.hold(secon)).sorted());
            System.out.println(myJoint.getList());
            mySet.add(myJoint);
          }
        break;
      }
      for (Entry<Joint, Integer> myEntry : myMap.entrySet()) {
        Joint myJoint = myEntry.getKey();
        boolean complete = true;
        for (final int index : IntRange.positive(voices)) {
          Joint mySub = myJoint.drop(index);
          complete &= myList.get(voices - 1).contains(mySub);
        }
        if (complete) {
          mySet.add(myJoint);
          ++count;
          // System.out.println(myJoint.getList().toString() + " -> " + myEntry.getValue());
        }
      }
      myList.add(mySet);
      System.out.println("d=" + division + " v=" + voices + " => " + count + "/" + myMap.size());
    }
  }
  // void html

  static void main() throws IOException {
    Collection<Musedata> collection = Canon.load(CanonConstants.WellTemperedClavier).musedataSet;
    Conditioner.quickStaticBuild(EnumSet.allOf(KeyMode.class), EnumSet.of(Natur.C), collection); // false
    Order1DivBase order1DivBase = Conditioner.getInstance().getOrder1DivBase();
    // ---
    File myDir = ExportStatic.INSTANCE.dumpOf(JointCompleteness.class);
    System.out.println(myDir);
    // MapComparator.
    for (int division : new IntRange(1, 5)) {
      JointCompleteness jointCompleteness = new JointCompleteness(division);
      for (int voice : new IntRange(2, 5)) {
        try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(myDir, "div" + division + "_voice" + voice + ".html").toPath())) {
          List<Joint> list = new ArrayList<>(jointCompleteness.myList.get(voice));
          Map<Joint, Integer> map = order1DivBase.getListJointMap(division, voice);
          // Collections.sort(myList, MapComparator.integerReverse(map));
          htmlUtf8.append("<table>\n");
          for (Joint joint : list) {
            htmlUtf8.append("<tr><td>" + new JointFormat(joint).myList + "<td>" + map.get(joint) + "</tr>\n");
          }
        }
      }
    }
  }
}
