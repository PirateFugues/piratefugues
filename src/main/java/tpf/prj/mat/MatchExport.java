// code by jph
package tpf.prj.mat;

import java.io.File;

import javax.swing.JOptionPane;

import sys.mat.IntegerMath;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.ScoreIO;
import tpf.dep.Score;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.mus.ScoreOps;

/* package */ enum MatchExport {
  ;
  static void of(MatchList matchList) {
    String myTitle = matchList.getTitle();
    int index = myTitle.indexOf(' ');
    String myName = index < 0 ? myTitle : myTitle.substring(0, index) + "_" + myTitle.substring(index + 1);
    String myString = JOptionPane.showInputDialog(null, "Title of book", ScoreIO.reduce(myName));
    if (myString != null) {
      myString = ScoreIO.reduce(myString);
      if (!myString.isEmpty()) {
        LilypondHeader myLilypondHeader = new LilypondHeader();
        myLilypondHeader.title = myTitle;
        LilypondWriter lilypondWriter = new LilypondWriter(myLilypondHeader);
        for (MatchItem matchItem : matchList.myVector) {
          Score myInput = ScoreIO.read(matchItem.tag());
          myInput.appendText(matchItem.ticksRange().min(), "[", false);
          myInput.appendText(matchItem.scoreEntry().ticks(), "*", false);
          myInput.appendText(matchItem.ticksRange().max() - 1, "]", false);
          int min = Math.floorDiv(matchItem.ticksRange().min(), myInput.measure()) * myInput.measure();
          int max = IntegerMath.ceilDiv(matchItem.ticksRange().max(), myInput.measure()) * myInput.measure();
          Score myScore = ScoreOps.clonePart(myInput, min, max);
          ExportOptions myExportOptions = ExportOptions.natural(myScore);
          lilypondWriter.append(new LilypondScore(myScore, myExportOptions));
        }
        try {
          File file = new File(LocalStatic.getExportBranch("books"), myString + ".ly");
          lilypondWriter.toFile(file);
          GlobalSwitch.navigateTo(file);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
      }
    }
  }
}
