// code by jph
package usr.dat;

import eng.enc.ScoreIO;
import eng.scr.Score;
import tpf.dat.Tag;
import tpf.dat.TagIO;

enum TextLyric0Convert {
  ;
  public static void of(Tag tag) {
    Score myScore = TagIO.read(tag);
    myScore.voices.get(0).lyric.putAll(myScore.text);
    myScore.text.clear();
    System.out.println(tag.file);
    ScoreIO.write(tag.file, myScore);
  }
}
