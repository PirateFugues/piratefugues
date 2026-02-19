// code by jph
package tpf.syn.tan;

import java.util.Map.Entry;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import tpf.syn.InlayBuffer;

public class TangentsGeodesic {
  final Score myScore;
  final Voice voice;
  final int mouse_ticks;

  public TangentsGeodesic(Score score, Voice voice, int mouse_ticks) {
    this.myScore = score;
    this.voice = voice;
    this.mouse_ticks = mouse_ticks;
  }

  public void extendAt(InlayBuffer inlayBuffer, Tangents tangents, TangentsBundle tangentsBundle, boolean glueRight) {
    Note last = voice.getEntryOver(mouse_ticks - 1).getValue().last();
    final int ticks = mouse_ticks - last.ticks();
    // ---
    final Note note = voice.getNote(ticks, true);
    final Entry<Integer, Torrent> next = voice.navigableMap.higherEntry(ticks);
    final Integer maxWidth = next == null ? null : next.getKey() - ticks - note.ticks();
    for (TangentsScore tangentsScore : tangentsBundle.collection)
      for (Torrent torrent : tangentsScore.solutionSet(tangents, myScore.division, note, myScore.keySignature, maxWidth)) {
        boolean myBoolean = true;
        if (next != null && maxWidth != null && glueRight && maxWidth < torrent.ticks()) {
          Note myRight = torrent.getNote(maxWidth, false);
          myBoolean &= next.getValue().first().tone().ivory().ivory() == myRight.tone().ivory().ivory();
        }
        if (myBoolean) {
          Torrent clone = maxWidth == null ? torrent.cloneTorrent() : torrent.cloneUntil(maxWidth);
          inlayBuffer.add(clone);
        }
      }
    inlayBuffer.flushed();
  }
}
