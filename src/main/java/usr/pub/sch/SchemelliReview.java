package usr.pub.sch;

import java.io.File;

import eng.enc.ly.LilypondHeader;
import eng.enc.ly.LilypondParam;
import eng.enc.ly.LilypondPdfFormat;
import eng.enc.ly.LilypondScore;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class SchemelliReview {
  public static void main(String[] args) {
    Musedata musedata = Musedatas.of("User_SchemelliReview");
    LilypondHeader myLilypondHeader = new LilypondHeader(null); // FIXME TPF
    myLilypondHeader.title = musedata.get2ndPart();
    LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
    for (Tag tag : musedata.getTagList()) {
      System.out.println(tag);
      Score score = TagIO.read(tag);
      LilypondParam myExportOptions = new LilypondParam(score);
      // myExportOptions.load(tag);
      myLilypondWriter.pageBreak();
      myLilypondWriter.append(new LilypondScore(score, LilypondPdfFormat.LAYOUT, myExportOptions));
    }
    try {
      final File myFile = new File(LocalStatic.getExportBranch("books"), musedata.get2ndPart() + ".ly");
      myLilypondWriter.toFile(myFile);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
