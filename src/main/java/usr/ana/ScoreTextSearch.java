// code by jph
package usr.ana;

import java.util.Arrays;

import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.gui.dat.MusedataProgressBar;

class ScoreTextSearch {
  final String myString;

  public ScoreTextSearch(String myString) {
    this.myString = myString;
  }

  MusedataVisitor myMusedataVisitor = new BaseMusedataVisitor() {
    @Override
    public void visit(Tag myTag) {
      // System.out.println(myTag);
      Score myScore = ScoreIO.read(myTag);
      int index = (myScore.title + myScore.comment).toLowerCase().indexOf(myString);
      if (0 <= index) {
        System.out.println(myTag);
      }
    }
  };

  public static void main(String[] args) {
    ScoreTextSearch myScoreSearch = new ScoreTextSearch("kripp");
    MusedataIterator.over(Musedatas.allValues(), Arrays.asList(new MusedataProgressBar(), myScoreSearch.myMusedataVisitor));
  }
}
