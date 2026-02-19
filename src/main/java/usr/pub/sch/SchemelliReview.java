// code by jph
package usr.pub.sch;

import java.io.File;

import ch.alpine.sonata.enc.ly.LilypondHeader;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.enc.ly.LilypondPdfFormat;
import ch.alpine.sonata.enc.ly.LilypondScore;
import ch.alpine.sonata.enc.ly.LilypondWriter;
import ch.alpine.sonata.scr.Score;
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
      LilypondParam myExportOptions = new LilypondParam();
      // myExportOptions.load(tag);
      myLilypondWriter.pageBreak();
      myLilypondWriter.append(new LilypondScore(score, LilypondPdfFormat.LAYOUT, myExportOptions));
    }
    try {
      final File myFile = new File(LocalStatic.getExportBranch("books"), musedata.get2ndPart() + ".ly");
      myLilypondWriter.toFile(myFile.toPath());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
