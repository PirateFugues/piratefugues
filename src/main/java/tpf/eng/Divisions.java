// code by jph
package tpf.eng;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import sys.mat.Ratio;

public class Divisions {
  public static List<Division> all(int ticks) { // intended for measure and quarter
    List<Division> myList = new ArrayList<>();
    List<Integer> myStart = new ArrayList<>();
    myStart.add(ticks);
    Divisions.all(myStart, myList);
    return myList;
  }

  private static void all(List<Integer> myStart, List<Division> myList) {
    int measure = myStart.get(myStart.size() - 1);
    boolean myBoolean = false;
    if (measure % 3 == 0) {
      List<Integer> myCopy = new ArrayList<>(myStart);
      myCopy.add(measure / 3);
      all(myCopy, myList);
      myBoolean = true;
    }
    if (measure % 2 == 0) {
      List<Integer> myCopy = new ArrayList<>(myStart);
      myCopy.add(measure / 2);
      all(myCopy, myList);
      myBoolean = true;
    }
    if (measure % 5 == 0) {
      List<Integer> myCopy = new ArrayList<>(myStart);
      myCopy.add(measure / 5);
      all(myCopy, myList);
      myBoolean = true;
    }
    if (measure % 7 == 0) {
      List<Integer> myCopy = new ArrayList<>(myStart);
      myCopy.add(measure / 7);
      all(myCopy, myList);
      myBoolean = true;
    }
    if (!myBoolean)
      myList.add(new Division(myStart));
  }

  private static List<Division> forMeter(int quarter, int measure, String ratio) {
    Ratio myRatio = Ratio.parseRatio(ratio);
    Meter myMeter = new Meter(myRatio.num, myRatio.den, quarter, measure); // in order to standardize input
    List<Division> myList = all(measure).stream().collect(Collectors.toList());
    return myList.size() == 1 ? myList
        : myList.stream() //
            .filter(myDivision -> new Meter(quarter, myDivision).equals(myMeter)) //
            .collect(Collectors.toList());
  }

  // TODO TPF Chopin_Preludes.prelude28-01 q=30 m=30 ratio=2/8 !!!
  public static Division best(int quarter, int measure, String ratio) {
    try {
      List<Division> myList = Divisions.forMeter(quarter, measure, ratio);
      return myList.get(myList.size() - 1);
    } catch (Exception myException) {
      System.out.println("q=" + quarter + " m=" + measure + " ratio=" + ratio);
      myException.printStackTrace();
    }
    return Division.FALLBACK;
  }

  public static void testCases() {
    {
      for (int c1 = 1; c1 < 10; ++c1)
        System.out.println(all(c1));
      System.out.println("---");
    }
    Divisions.forMeter(4 * 2 * 3, 12 * 2 * 3, "6/8").forEach(System.out::println);
    System.out.println("---");
    // ---
    Divisions.forMeter(4, 16 + 8, "3/2").forEach(System.out::println);
    Divisions.forMeter(4, 16 + 8, "6/4").forEach(System.out::println);
    System.out.println("---");
    // ---
    Divisions.forMeter(8, 32, "1/1").forEach(System.out::println);
    Divisions.forMeter(8, 32, "2/2").forEach(System.out::println);
    Divisions.forMeter(8, 32, "4/4").forEach(System.out::println);
    System.out.println("---");
    {
      System.out.println("out 1");
      Divisions.forMeter(6, 48, "8/4").forEach(System.out::println);
      System.out.println("out 2");
      System.out.println(best(6, 48, "8/4"));
      System.out.println(best(8, 64, "8/4"));
      Meter myMeter = new Meter(8, 4, 8, 64); // in order to standardize input
      System.out.println(myMeter);
      all(64).forEach(System.out::println);
      all(64).stream() //
          .map(myD -> new Meter(8, myD)) //
          .forEach(System.out::println);
    }
    {
      // Division myDivision = Division.fromFactorList(Arrays.asList(new Integer[] {}));
      // System.out.println("here " + myDivision.myList);
      System.out.println("--- THIS IS IT");
      for (Division myDivision : Divisions.all(12))
        System.out.println(myDivision.getFactorList() + " " + new Meter(8, myDivision));
      // ---
      System.out.println("---");
      for (Division myDivision : Divisions.all(12))
        System.out.println(myDivision.getFactorList() + " " + new Meter(4, myDivision));
      System.out.println("---");
      for (Division myDivision : Divisions.all(48))
        System.out.println(myDivision.getFactorList() + " " + new Meter(12, myDivision));
      for (Division myDivision : Divisions.all(9))
        System.out.println(myDivision.getFactorList() + " " + new Meter(2, myDivision));
      System.out.println("---");
      for (Division myDivision : Divisions.all(32)) {
        System.out.println(new Meter(8, myDivision).toString());
      }
      // System.out.println(myDivision.meterString(6));
    }
  }
}
