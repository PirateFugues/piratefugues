// code by jph
package usr.dat;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Score;

enum TextLyric0Convert {
  ;
  public static void of(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    myScore.voices.get(0).lyric.putAll(myScore.text);
    myScore.text.clear();
    System.out.println(myTag.file);
    ScoreIO.write(myTag.file, myScore);
  }
}
