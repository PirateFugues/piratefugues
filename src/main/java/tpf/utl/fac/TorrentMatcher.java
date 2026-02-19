// code by jph
package tpf.utl.fac;

import java.util.Map.Entry;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.TorrentEncoder;
import sys.mat.IntRange;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;

public abstract class TorrentMatcher extends ItemMatcher {
  /** provides title to matcher */
  private final Torrent myTemplate;
  protected final String pattern;

  public TorrentMatcher(Score myScore, Torrent myTemplate) {
    this.myTemplate = myTemplate;
    pattern = encode(myScore, myTemplate);
  }

  protected abstract String encode(Score score, Torrent myTorrent);

  private final int getLength() {
    return myTemplate.list.size();
  }

  @Override
  protected final void protected_visit(Tag tag, Score score) {
    int voice = 0;
    for (Voice myVoice : score.voices) {
      for (Entry<Integer, Torrent> myEntry : myVoice.navigableMap.entrySet()) {
        final int ticks = myEntry.getKey();
        Torrent myTorrent = myEntry.getValue();
        String torrent = encode(score, myTorrent);
        int index = torrent.indexOf(pattern);
        if (0 <= index) {
          String myString = "in " + voice;
          IntRange myTicksRange = TorrentEncoder.locate(ticks, myTorrent, index, getLength());
          reportMatch(new ScoreEntry(myTicksRange.min(), voice), myString, myTicksRange);
        }
      }
      ++voice;
    }
  }

  @Override
  public Plugin style(ScoreModel scoreModel, MatchItem matchItem) {
    // System.out.println(myMatchItem.myScoreEntry);
    Voice myVoice = scoreModel.myScore.voices.get(matchItem.scoreEntry().voice());
    myVoice.motif.put(matchItem.scoreEntry().ticks(), getLength());
    // scoreModel.audioModel.dynamicsLibrary = 5;
    return Plugin.Tower;
  }

  @Override
  protected final String protected_getTitle() {
    return myTemplate.list.toString() + " " + getDescription();
  }

  protected abstract String getDescription();
}
