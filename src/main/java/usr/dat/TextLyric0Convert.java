// code by jph
package usr.dat;

import eng.scr.Score;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

enum TextLyric0Convert {
  ;
  public static void of(Tag tag) {
    Score myScore = ScoreIO.read(tag);
    myScore.voices.get(0).lyric.putAll(myScore.text);
    myScore.text.clear();
    System.out.println(tag.file);
    ScoreIO.write(tag.file, myScore);
  }
}
