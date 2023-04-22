// code by jph
package tpf.eng.dia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import sys.mat.IntRange;
import tpf.eng.Diatone;
import tpf.eng.Natur;
import tpf.eng.Tone;
import tpf.eng.Tones;

/** only used as key for {@link Hepta} */
class HeptaVector implements Serializable {
  private static final int[] FACTOR = { 1, 5, 25, 125, 625, 3125, 15625 };
  private static final char[] ACCIDENTAL = { '$', '&', '.', '#', 'x' };
  private static final Map<Character, Integer> MAP = new HashMap<>();
  static {
    MAP.put('$', -2);
    MAP.put('&', -1);
    MAP.put('.', +0);
    MAP.put('#', +1);
    MAP.put('x', +2);
  }

  // ---
  static int hashCode(int[] myInt) {
    int sum = 0;
    for (int count : new IntRange(myInt.length))
      sum += (myInt[count] + 2) * FACTOR[count];
    return sum;
  }

  // ---
  private final int[] myInt = new int[7];
  private final int hash;

  HeptaVector(int type) {
    for (int count : new IntRange(myInt.length))
      myInt[count] = Math.floorDiv(type + (12 - 2 * count) % 7, 7);
    // ---
    hash = hashCode(myInt);
  }

  HeptaVector(int[] myCopy) {
    System.arraycopy(myCopy, 0, myInt, 0, myInt.length);
    hash = hashCode(myInt);
  }

  /** @param collection tones covering */
  HeptaVector(Collection<Tone> collection) {
    Set<Diatone> set = EnumSet.allOf(Diatone.class);
    // does not test for consistency
    for (Tone tone : collection) {
      Diatone diatone = tone.diatone;
      if (!set.remove(diatone))
        throw new RuntimeException("double " + diatone);
      myInt[diatone.ordinal()] = tone.alter;
    }
    if (!set.isEmpty())
      throw new RuntimeException("missing " + set);
    // ---
    hash = hashCode(myInt);
  }

  /** @param myString
   * @return null, if argument is not valid */
  static HeptaVector fromString(String myString) {
    try {
      int[] myInt = new int[7];
      for (int count : new IntRange(myInt.length))
        myInt[count] = MAP.get(myString.charAt(count));
      return new HeptaVector(myInt);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    return null;
  }

  int getAlter(int ivory) {
    return myInt[ivory];
  }

  int[] getAlters() {
    int[] myCopy = new int[7];
    System.arraycopy(myInt, 0, myCopy, 0, myInt.length);
    return myCopy;
  }

  // private HeptaVector rotate(int shift) {
  // int[] myCopy = new int[7];
  // for (int count : new IntRange(myInt.length))
  // myCopy[count] = myInt[IntegerMath.mod(count - shift, myInt.length)];
  // return new HeptaVector(myCopy);
  // }
  HeptaVector withModified(Diatone myDiatone, int alter) {
    int[] myCopy = getAlters();
    myCopy[myDiatone.ordinal()] = alter;
    return new HeptaVector(myCopy);
  }

  int distance(HeptaVector myDiatonicVector) {
    int sum = 0;
    for (int count : new IntRange(myInt.length))
      sum += Math.abs(myInt[count] - myDiatonicVector.myInt[count]);
    return sum;
  }

  Tone getTone(int ivory) {
    return Tone.from(ivory, myInt[Math.floorMod(ivory, 7)]);
  }

  boolean containsTone(Tone myTone) {
    return myInt[myTone.diatone.ordinal()] == myTone.alter;
  }

  boolean containsPitch(int pitch) {
    for (Diatone myDiatone : Diatone.values())
      if (Math.floorMod(myDiatone.white() + myInt[myDiatone.ordinal()] - pitch, 12) == 0)
        return true;
    return false;
  }

  Set<Natur> getNaturSet() {
    Set<Natur> mySet = EnumSet.noneOf(Natur.class);
    for (Diatone myDiatone : Diatone.values())
      mySet.add(Natur.fromPitch(myDiatone.white() + myInt[myDiatone.ordinal()]));
    return mySet;
  }

  List<Tone> getTones() {
    List<Tone> myList = new ArrayList<>(7);
    for (Diatone myDiatone : Diatone.values())
      myList.add(Tones.mod12(myDiatone, myInt[myDiatone.ordinal()]));
    return myList;
  }

  @Override
  public String toString() {
    StringBuilder myStringBuilder = new StringBuilder();
    for (int count : new IntRange(myInt.length))
      myStringBuilder.append(String.format("%c", ACCIDENTAL[myInt[count] + 2]));
    return myStringBuilder.toString();
  }

  @Override
  public int hashCode() {
    return hash;
  }

  @Override
  public boolean equals(Object myObject) {
    HeptaVector myHeptaVector = (HeptaVector) myObject;
    return hash == myHeptaVector.hash;
  }
}
