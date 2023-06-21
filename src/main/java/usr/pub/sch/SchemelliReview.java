package usr.pub.sch;

import java.io.File;

import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;

public class SchemelliReview {
  public static void main(String[] args) {
    Musedata myMusedata = Musedatas.of("User_SchemelliReview");
    LilypondHeader myLilypondHeader = new LilypondHeader();
    myLilypondHeader.title = myMusedata.get2ndPart();
    LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
    for (Tag myTag : myMusedata.getTagList()) {
      System.out.println(myTag);
      Score myScore = ScoreIO.read(myTag);
      ExportOptions myExportOptions = new ExportOptions(myScore);
      myExportOptions.load(myTag);
      myLilypondWriter.pageBreak();
      myLilypondWriter.append(new LilypondScore(myScore, myExportOptions));
    }
    try {
      final File myFile = new File(LocalStatic.getExportBranch("books"), myMusedata.get2ndPart() + ".ly");
      myLilypondWriter.toFile(myFile);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }
}
