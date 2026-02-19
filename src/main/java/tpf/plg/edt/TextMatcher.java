// code by jph
package tpf.plg.edt;

import java.awt.Point;
import java.util.NavigableMap;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.lyr.LyricString;
import ch.alpine.sonata.lyr.LyricsFormatter;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.gui.StringInputDialog;
import tpf.prj.mat.ItemMatcher;

public class TextMatcher extends ItemMatcher {
  public static void userQuery(ScoreModel scoreModel, Point point) {
    StringInputDialog stringInputDialog = new StringInputDialog("", false) {
      @Override
      public void textAction(String string) {
        scoreModel.searchThread(new TextMatcher(string, false));
        shutdown();
      }
    };
    stringInputDialog.setLabel("Search for lyrics or text");
    stringInputDialog.setPoint(point);
    stringInputDialog.showBlocking();
  }

  final String string;

  public TextMatcher(String string, boolean isRegex) {
    this.string = string.trim().toLowerCase();
  }

  @Override
  protected void protected_visit(Tag tag, Score score) {
    if (0 <= score.title.toLowerCase().indexOf(string)) {
      int ticks = score.entry().orElse(0);
      reportMatch(ScoreEntry.ticksMark(ticks), "[in title]", new IntRange(ticks, ticks + 1));
    }
    if (0 <= score.comment.toLowerCase().indexOf(string)) {
      int ticks = score.entry().orElse(0);
      reportMatch(ScoreEntry.ticksMark(ticks), "[in comment]", new IntRange(ticks, ticks + 1));
    }
    int _voice = 0;
    for (Voice voice : score.voices) {
      handle(_voice, voice.lyric);
      ++_voice;
    }
    handle(ScoreEntry.ticksMark(0).voice(), score.text);
  }

  private void handle(int voice, NavigableMap<Integer, String> text) {
    LyricsFormatter lyricsFormatter = new LyricsFormatter(text, true);
    for (LyricString lyricString : lyricsFormatter.list)
      if (0 <= lyricString.string.toLowerCase().indexOf(string))
        reportMatch(new ScoreEntry(lyricString.ticksRange.min(), voice), lyricString.string, lyricString.ticksRange);
  }

  @Override
  protected String protected_getTitle() {
    return string;
  }
}
