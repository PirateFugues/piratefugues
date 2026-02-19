// code by jph
package tpf.syn.ten;

import java.util.Collection;
import java.util.LinkedList;
import java.util.stream.Stream;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.scr.Score;

public class TensionBundle {
  final Collection<TensionScore> collection = new LinkedList<>();

  public void feed(Score score) {
    if (!score.isKeyModeValid)
      System.out.println("don't feed invalid keymodes to tension bundle");
    collection.add(new TensionScore(score));
  }

  public Stream<TensionScore> getWith(KeyMode keyMode) {
    return collection.stream().filter(tensionScore -> tensionScore.myScore.hasKeyMode(keyMode));
  }
}
