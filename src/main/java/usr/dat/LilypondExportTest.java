// code by jph
package usr.dat;

import java.io.File;

import sys.DesktopHelper;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondConstants;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.mus.Score;
import tpf.utl.ext.Lilypond;

public class LilypondExportTest {
  public static void main(String[] args) {
    Tag myTag = Tag.from(Musedata.of("Schemelli_PianoEdition"), "sch0499");
    Score myScore = ScoreIO.read(myTag);
    {
      ExportOptions myExportOptions = ExportOptions.natural(myScore);
      File myLyFile = new File( //
          "/media/datahaki/data/TPF_transient/export/Lilypond/review/review.ly");
      try {
        LilypondHeader myLilypondHeader = new LilypondHeader();
        myLilypondHeader.global_staff_size = 20;
        myLilypondHeader.paper_size = "a4";
        myLilypondHeader.landscape = true;
        myLilypondHeader.paper.add(LilypondConstants.indentZero);
        myLilypondHeader.paper.add(LilypondConstants.system_system_spacing_padding(5));
        // myLilypondHeader.paper.add(LilypondConstants.annotate_spacing);
        myExportOptions.partition = myExportOptions.partition_clefs;
        // LilypondStatics.singleScore(myLyFile, myScore, myExportOptions, myLilypondHeader);
        LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
        {
          LilypondScore myLilypondScore = new LilypondScore(myScore, myExportOptions);
          myLilypondScore.lyricsAboveStaff = true;
          myLilypondScore.lyricsSwitchStaff = true;
          // myLilypondScore.layout.add(LilypondConstants.layoutStaff(24));
          myLilypondWriter.tocItem(myScore);
          myLilypondWriter.append(myLilypondScore);
        }
        // ---
        myLilypondWriter.toFile(myLyFile);
        Lilypond myLilypond = new Lilypond(myLyFile);
        myLilypond.delete_old = true;
        myLilypond.pdf = true;
        myLilypond.png = true;
        myLilypond.compile(); // ideally the compilation process should happen in a separate thread with
        DesktopHelper.navigateTo(myLyFile);
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    }
    // System.out.println("--- " + myFile);
  }
}
