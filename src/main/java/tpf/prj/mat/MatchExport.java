// code by jph
package tpf.prj.mat;

import java.io.File;

import javax.swing.JOptionPane;

import ch.alpine.bridge.lang.FriendlyFormat;
import eng.enc.api.ExportOptions;
import eng.enc.ly.LilypondHeader;
import eng.enc.ly.LilypondScore;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import eng.utl.ScoreOps;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.TagIO;

/* package */ enum MatchExport {
  ;
  static void of(MatchList matchList) {
    String myTitle = matchList.getTitle();
    int index = myTitle.indexOf(' ');
    String myName = index < 0 ? myTitle : myTitle.substring(0, index) + "_" + myTitle.substring(index + 1);
    String myString = JOptionPane.showInputDialog(null, "Title of book", FriendlyFormat.safeFileTitle(myName));
    if (myString != null) {
      myString = FriendlyFormat.safeFileTitle(myString);
      if (!myString.isEmpty()) {
        LilypondHeader myLilypondHeader = new LilypondHeader();
        myLilypondHeader.title = myTitle;
        LilypondWriter lilypondWriter = new LilypondWriter(myLilypondHeader);
        for (MatchItem matchItem : matchList.collection) {
          Score myInput = TagIO.read(matchItem.tag());
          myInput.appendText(matchItem.ticksRange().min(), "[", false);
          myInput.appendText(matchItem.scoreEntry().ticks(), "*", false);
          myInput.appendText(matchItem.ticksRange().max() - 1, "]", false);
          int min = Math.floorDiv(matchItem.ticksRange().min(), myInput.measure()) * myInput.measure();
          int max = Math.ceilDiv(matchItem.ticksRange().max(), myInput.measure()) * myInput.measure();
          Score score = ScoreOps.clonePart(myInput, min, max);
          ExportOptions exportOptions = ExportOptions.natural(score);
          lilypondWriter.append(new LilypondScore(score, exportOptions));
        }
        try {
          File file = new File(LocalStatic.getExportBranch("books"), myString + ".ly");
          lilypondWriter.toFile(file);
          GlobalSwitch.navigateTo(file);
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
    }
  }
}
