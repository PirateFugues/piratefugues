// code by jph
package usr.ana;

import java.util.List;

import ch.alpine.sonata.scr.Score;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.gui.dat.MusedataProgressBar;

class ScoreTextSearch {
  final String string;

  public ScoreTextSearch(String string) {
    this.string = string;
  }

  MusedataVisitor myMusedataVisitor = new BaseMusedataVisitor() {
    @Override
    public void visit(Tag tag) {
      Score score = TagIO.read(tag);
      int index = (score.title + score.comment).toLowerCase().indexOf(string);
      if (0 <= index) {
        System.out.println(tag);
      }
    }
  };

  public static void main(String[] args) {
    ScoreTextSearch myScoreSearch = new ScoreTextSearch("kripp");
    MusedataIterator.over(Musedatas.allValues(), List.of(new MusedataProgressBar(), myScoreSearch.myMusedataVisitor));
  }
}
