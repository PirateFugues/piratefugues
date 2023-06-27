// code by jph
package usr.ana;

import java.util.Arrays;

import eng.scr.Score;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.gui.dat.MusedataProgressBar;

class ScoreTextSearch {
  final String string;

  public ScoreTextSearch(String string) {
    this.string = string;
  }

  MusedataVisitor myMusedataVisitor = new BaseMusedataVisitor() {
    @Override
    public void visit(Tag tag) {
      Score score = ScoreIO.read(tag);
      int index = (score.title + score.comment).toLowerCase().indexOf(string);
      if (0 <= index) {
        System.out.println(tag);
      }
    }
  };

  public static void main(String[] args) {
    ScoreTextSearch myScoreSearch = new ScoreTextSearch("kripp");
    MusedataIterator.over(Musedatas.allValues(), Arrays.asList(new MusedataProgressBar(), myScoreSearch.myMusedataVisitor));
  }
}
