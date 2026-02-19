// code by jph
package usr.ana;

import java.util.Map.Entry;
import java.util.Optional;

import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Normalization;
import sys.mat.Ratio;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.OverviewHtml;
import tpf.gui.MeasureCounter;
import tpf.utl.fac.MotifExtraction;

class ThemeOverview extends OverviewHtml {
  @Override
  public void visit(Tag tag) {
    Score myScore = TagIO.read(tag);
    MotifExtraction.repertoire(myScore);
    Optional<Integer> myOptional = myScore.entry();
    if (myOptional.isPresent()) {
      int entry = myOptional.get();
      Torrent myMaterial = null;
      for (Voice myVoice : myScore.voices)
        if (myVoice.navigableMap.containsKey(entry)) {
          myMaterial = myVoice.navigableMap.get(entry);
          if (myMaterial.attributes.isAppended()) {
            break;
          }
          myMaterial = null;
        }
      if (myMaterial != null) {
        final int index = myMaterial.attributes.getIndex();
        appendln("<p>" + tag.title + ": <b>" + myScore.title + "</b>");
        appendln("<table border=1>");
        MeasureCounter myMeasureCounter = MeasureCounter.createFor(myScore);
        final int measure = myScore.measure();
        // ---
        StringBuilder myHr = new StringBuilder();
        StringBuilder myRw = new StringBuilder();
        for (int ticks = 0; ticks < myScore.ticks(); ticks += measure) {
          myHr.append("<td>");
          int m = myMeasureCounter.measureOf(ticks);
          if (m % 4 == 0)
            myHr.append("<small>" + m + "</small>");
          // ---
          myRw.append("<td>");
          for (Voice myVoice : myScore.voices) {
            for (Entry<Integer, Torrent> myEntry : myVoice.navigableMap.subMap(ticks, ticks + measure).entrySet()) {
              Torrent myTorrent = myEntry.getValue();
              if (myTorrent.attributes.getIndex() == index) {
                int delta = Normalization.estimateIvoryDelta(myTorrent, myMaterial);
                int mod = Math.floorMod(delta, 7);
                Ratio myRatio = new Ratio(myTorrent.list.size(), myMaterial.list.size());
                boolean myD = 0.74 < myRatio.toDouble();
                if (myD)
                  myRw.append("<b>");
                myRw.append(mod + " ");
                if (myD)
                  myRw.append("</b>");
              }
            }
          }
        }
        appendln("<tr>" + myHr + "</tr>");
        appendln("<tr>" + myRw + "</tr>");
        appendln("</table>");
      }
    }
  }

  public static void main(String[] args) {
    quickTest(new ThemeOverview());
  }
}
