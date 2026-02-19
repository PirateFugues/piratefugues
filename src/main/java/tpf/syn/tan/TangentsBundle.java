// code by jph
package tpf.syn.tan;

import java.util.Collection;
import java.util.LinkedList;

import ch.alpine.sonata.scr.Score;

public class TangentsBundle {
  final Collection<TangentsScore> collection = new LinkedList<>();

  public int size() {
    return collection.size();
  }

  public void feed(Score score) {
    collection.add(new TangentsScore(score));
  }

  public boolean anyMatch(Tangents myTangents) {
    return collection.stream() //
        .anyMatch(myTangentsScore -> myTangentsScore.map.containsKey(myTangents)); //
    // .flatMap(myTangentsScore -> myTangentsScore.myMap.keySet().stream()) //
    // .anyMatch(tangents -> tangents.equals(myTangents));
  }

  public int count(Tangents myTangents) {
    return (int) collection.stream() //
        .filter(myTangentsScore -> myTangentsScore.map.containsKey(myTangents)) //
        .count();
  }

  public static TangentsBundle singleton(TangentsScore myTangentsScore) {
    TangentsBundle myTangentsBundle = new TangentsBundle();
    myTangentsBundle.collection.add(myTangentsScore);
    return myTangentsBundle;
  }
}
