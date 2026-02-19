// code by jph
package tpf.utl.lin;

import java.util.Collections;

import ch.alpine.sonata.scr.Score;
import sys.dat.Manager;
import tpf.dat.can.Canon;
import tpf.eng.mod.ScoreModel;

enum SequenceMatcherDemo {
  ;
  public static void main(String[] args) {
    Canon canon = new Canon("BenchmarkBach");
    System.out.println(canon.musedataSet);
    ScoreModel scoreModel = new ScoreModel(new Manager(), new Score(), Collections.emptySet());
    scoreModel.musedataSet.addAll(canon.musedataSet);
    scoreModel.searchThread(new SequenceMatcher(-1, new int[] { 0 }));
  }
}
