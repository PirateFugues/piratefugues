// code by jph
package tpf.eng.mod;

import ch.alpine.sonata.ClipboardMap;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.FiguredBass;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.Triad;

public class ScoreClipboard {
  public static ScoreClipboard global = new ScoreClipboard();
  // ---
  private Torrent torrent = null;

  public void copyTorrent(Torrent torrent) {
    this.torrent = torrent.cloneTorrent(); // original must be cloned
  }

  public Torrent pasteTorrent() {
    return torrent == null ? null : torrent.cloneTorrent(); // clipboard must be cloned for multiple insertions
  }

  // ---
  private ScoreArray scoreArray = null;

  public boolean hasScoreArray(int voices) {
    return scoreArray != null && scoreArray.voices() == voices;
  }

  public boolean hasContent(int voices) {
    return hasScoreArray(voices);
  }

  public void setScoreArray(ScoreArray scoreArray) {
    this.scoreArray = scoreArray;
  }

  public ScoreArray getScoreArray() {
    return scoreArray;
  }

  private ClipboardMapList<Ornament> shake = new ClipboardMapList<>();
  private ClipboardMapList<Dynamic> press = new ClipboardMapList<>();
  private ClipboardMapList<String> lyric = new ClipboardMapList<>();
  private ClipboardMapList<FiguredBass> fbass = new ClipboardMapList<>();
  // ---
  // private ClipboardMap<Hepta> hepta = new ClipboardMap<>();
  ClipboardMap<Triad> chord = new ClipboardMap<>();
  private ClipboardMap<String> text = new ClipboardMap<>();

  public void setScoreMaps(Score score, int beg, int end) {
    shake.setContent(beg, score.voices.stream().map(myVoice -> myVoice.shake.subMap(beg, end)));
    press.setContent(beg, score.voices.stream().map(myVoice -> myVoice.press.subMap(beg, end)));
    lyric.setContent(beg, score.voices.stream().map(myVoice -> myVoice.lyric.subMap(beg, end)));
    fbass.setContent(beg, score.voices.stream().map(myVoice -> myVoice.fbass.subMap(beg, end)));
    // ---
    // hepta.setContent(beg, score.hepta.subMap(beg, end));
    chord.setContent(beg, score.triad.subMap(beg, end));
    text.setContent(beg, score.text.subMap(beg, end));
  }

  public void getScoreMaps(Score score, int beg) {
    shake.getContent(beg, score.voices.stream().map(myVoice -> myVoice.shake));
    press.getContent(beg, score.voices.stream().map(myVoice -> myVoice.press));
    lyric.getContent(beg, score.voices.stream().map(myVoice -> myVoice.lyric));
    fbass.getContent(beg, score.voices.stream().map(myVoice -> myVoice.fbass));
    // ---
    // hepta.getContent(beg, score.hepta);
    chord.getContent(beg, score.triad);
    text.getContent(beg, score.text);
  }
}
