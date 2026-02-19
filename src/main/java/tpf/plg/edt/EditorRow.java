// code by jph
package tpf.plg.edt;

import java.awt.Graphics2D;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.gui.row.TorrentRow;
import tpf.syn.InlayBuffer;
import tpf.syn.tan.Tangents;
import tpf.syn.tan.TangentsBundle;
import tpf.syn.tan.TangentsGeodesic;
import tpf.syn.tan.TangentsVoice;

final class EditorRow extends TorrentRow {
  EditorRow(final VoiceModel voiceModel) {
    super(List.of(voiceModel));
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    if (scoreModel.displayConfiguration.extension) {
      NavigableMap<Integer, Torrent> navigableMap = getFirstVoiceModel().voice.navigableMap;
      IntRange myTicksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) navigableMap.keySet());
      for (Entry<Integer, Torrent> myEntry : myTicksRange.capMap(navigableMap).entrySet()) {
        final int ticks = myEntry.getKey() + myEntry.getValue().ticks();
        if (!navigableMap.containsKey(ticks))
          renderTangents(graphics, ticks);
      }
    }
  }

  private void renderTangents(Graphics2D graphics, int ticks) {
    Score score = scoreModel.myScore;
    InlayBuffer inlayBuffer = new InlayBuffer();
    TangentsVoice tangentsVoice = new TangentsVoice(scoreModel.myScore.division, getFirstVoiceModel().voice); // here, so that updated while dragging
                                                                                                              // note
    Tangents transit = tangentsVoice.getLowerTransit(ticks);
    TangentsGeodesic tangentsOffset = new TangentsGeodesic(score, getFirstVoiceModel().voice, ticks);
    tangentsOffset.extendAt(inlayBuffer, transit, TangentsBundle.singleton(scoreModel.tangentsScore), false);
    // ---
    shadeTorrents(graphics, ticks, inlayBuffer, 2 * score.measure());
  }
}
