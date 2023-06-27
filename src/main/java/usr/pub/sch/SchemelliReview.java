package usr.pub.sch;

import java.io.File;

import eng.enc.api.ExportOptions;
import eng.enc.ly.LilypondHeader;
import eng.enc.ly.LilypondScore;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

public class SchemelliReview {
  public static void main(String[] args) {
    Musedata musedata = Musedatas.of("User_SchemelliReview");
    LilypondHeader myLilypondHeader = new LilypondHeader();
    myLilypondHeader.title = musedata.get2ndPart();
    LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
    for (Tag tag : musedata.getTagList()) {
      System.out.println(tag);
      Score score = ScoreIO.read(tag);
      ExportOptions myExportOptions = new ExportOptions(score);
      // myExportOptions.load(tag);
      myLilypondWriter.pageBreak();
      myLilypondWriter.append(new LilypondScore(score, myExportOptions));
    }
    try {
      final File myFile = new File(LocalStatic.getExportBranch("books"), musedata.get2ndPart() + ".ly");
      myLilypondWriter.toFile(myFile);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
