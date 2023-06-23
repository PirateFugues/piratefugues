// code by jph
package tpf.prj.mat;

import java.io.File;

import javax.swing.JOptionPane;

import sys.mat.IntegerMath;
import tpf.cfg.LocalStatic;
import tpf.dat.ScoreIO;
import tpf.dep.Score;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.mus.ScoreOps;
import tpf.utl.ExploreExternal;

class MatchExport {
  static void of(MatchList myMatchList) {
    String myTitle = myMatchList.getTitle();
    int index = myTitle.indexOf(' ');
    String myName = index < 0 ? myTitle : myTitle.substring(0, index) + "_" + myTitle.substring(index + 1);
    String myString = JOptionPane.showInputDialog(null, "Title of book", ScoreIO.reduce(myName));
    if (myString != null) {
      myString = ScoreIO.reduce(myString);
      if (!myString.isEmpty()) {
        LilypondHeader myLilypondHeader = new LilypondHeader();
        myLilypondHeader.title = myTitle;
        LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
        for (MatchItem myMatchItem : myMatchList.myVector) {
          Score myInput = ScoreIO.read(myMatchItem.myTag);
          myInput.appendText(myMatchItem.myTicksRange.min(), "[", false);
          myInput.appendText(myMatchItem.myScoreEntry.ticks(), "*", false);
          myInput.appendText(myMatchItem.myTicksRange.max() - 1, "]", false);
          int min = Math.floorDiv(myMatchItem.myTicksRange.min(), myInput.measure()) * myInput.measure();
          int max = IntegerMath.ceilDiv(myMatchItem.myTicksRange.max(), myInput.measure()) * myInput.measure();
          Score myScore = ScoreOps.clonePart(myInput, min, max);
          ExportOptions myExportOptions = ExportOptions.natural(myScore);
          myLilypondWriter.append(new LilypondScore(myScore, myExportOptions));
        }
        try {
          File myFile = new File(LocalStatic.getExportBranch("books"), myString + ".ly");
          myLilypondWriter.toFile(myFile);
          ExploreExternal.navigateTo(myFile);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
      }
    }
  }
}
