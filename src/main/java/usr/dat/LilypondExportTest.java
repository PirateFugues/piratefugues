// code by jph
package usr.dat;

import java.io.File;

import eng.enc.api.StaffPartition;
import eng.enc.ly.LilypondConstants;
import eng.enc.ly.LilypondHeader;
import eng.enc.ly.LilypondParam;
import eng.enc.ly.LilypondScore;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import sys.DesktopHelper;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.utl.ext.Lilypond;

public class LilypondExportTest {
  public static void main(String[] args) {
    Tag tag = Tag.from(Musedatas.of("Schemelli_PianoEdition"), "sch0499");
    Score score = TagIO.read(tag);
    {
      LilypondParam myExportOptions = new LilypondParam(score);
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
        myExportOptions.partition = StaffPartition.getClefPartition(score);
        // LilypondStatics.singleScore(myLyFile, myScore, myExportOptions, myLilypondHeader);
        LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
        {
          LilypondScore myLilypondScore = new LilypondScore(score, myExportOptions);
          myLilypondScore.lyricsAboveStaff = true;
          myLilypondScore.lyricsSwitchStaff = true;
          // myLilypondScore.layout.add(LilypondConstants.layoutStaff(24));
          myLilypondWriter.tocItem(score);
          myLilypondWriter.append(myLilypondScore);
        }
        // ---
        myLilypondWriter.toFile(myLyFile);
        Lilypond myLilypond = new Lilypond(myLyFile);
        myLilypond.delete_old = true;
        myLilypond.pdf = true;
        myLilypond.png = true;
        myLilypond.compile(GlobalSwitch.GLOBAL.lilypond.toString()); // ideally the compilation process should happen in a separate thread with
        DesktopHelper.navigateTo(myLyFile);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
    // System.out.println("--- " + myFile);
  }
}
