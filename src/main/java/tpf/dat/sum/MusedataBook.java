// code by jph
package tpf.dat.sum;

import java.io.File;

import sys.Filename;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.mus.Score;
import tpf.gui.GlobalSwitch;

public class MusedataBook extends Overview {
  final File file;
  final LilypondWriter lilypondWriter;
  final ExportOptions myExportOptions;

  public MusedataBook(File file, String string, ExportOptions exportOptions) throws Exception {
    this.file = file;
    LilypondHeader lilypondHeader = new LilypondHeader();
    lilypondHeader.title = string;
    lilypondWriter = new LilypondWriter(lilypondHeader);
    this.myExportOptions = exportOptions;
  }

  @Override
  public void start(int total) {
    setOpenWhenDone(); // selfie
  }

  @Override
  public void visit(Tag tag) {
    Score score = ScoreIO.read(tag);
    ExportOptions myExportSpec = new ExportOptions(score); // create default
    myExportSpec.load(tag); //
    myExportOptions.partition = myExportSpec.partition; // only partition is used
    lilypondWriter.append(new LilypondScore(score, myExportOptions));
  }

  @Override
  protected void close() {
    try {
      lilypondWriter.toFile(file);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  @Override
  protected void openAction() {
    GlobalSwitch.open(new Filename(file).withExtension("pdf"));
  }
}
