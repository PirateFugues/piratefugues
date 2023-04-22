// code by jph
package tpf.utl.fac;

import java.util.Map.Entry;

import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.gui.TicksRange;
import tpf.plg.Plugin;
import tpf.prj.mat.ItemMatcher;
import tpf.prj.mat.MatchItem;
import tpf.syn.Torrent;

public abstract class TorrentMatcher extends ItemMatcher {
  /** provides title to matcher */
  private final Torrent myTemplate;
  protected final String pattern;

  public TorrentMatcher(Score myScore, Torrent myTemplate) {
    this.myTemplate = myTemplate;
    pattern = encode(myScore, myTemplate);
  }

  protected abstract String encode(Score myScore, Torrent myTorrent);

  private final int getLength() {
    return myTemplate.list.size();
  }

  @Override
  protected final void protected_visit(Tag myTag, Score myScore) {
    int voice = 0;
    for (Voice myVoice : myScore.voices) {
      for (Entry<Integer, Torrent> myEntry : myVoice.navigableMap.entrySet()) {
        final int ticks = myEntry.getKey();
        Torrent myTorrent = myEntry.getValue();
        String torrent = encode(myScore, myTorrent);
        int index = torrent.indexOf(pattern);
        if (0 <= index) {
          String myString = "in " + voice;
          TicksRange myTicksRange = TorrentEncoder.locate(ticks, myTorrent, index, getLength());
          reportMatch(new ScoreEntry(myTicksRange.min, voice), myString, myTicksRange);
        }
      }
      ++voice;
    }
  }

  @Override
  public Plugin style(ScoreModel myScoreModel, MatchItem myMatchItem) {
    // System.out.println(myMatchItem.myScoreEntry);
    Voice myVoice = myScoreModel.myScore.voices.get(myMatchItem.myScoreEntry.voice());
    myVoice.motif.put(myMatchItem.myScoreEntry.ticks(), getLength());
    myScoreModel.audioModel.dynamicsLibrary = 5;
    return Plugin.Tower;
  }

  @Override
  protected final String protected_getTitle() {
    return myTemplate.list.toString() + " " + getDescription();
  }

  protected abstract String getDescription();
}
