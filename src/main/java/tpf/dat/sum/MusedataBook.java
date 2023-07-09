// code by jph
package tpf.dat.sum;

import java.io.File;

import eng.enc.ly.LilypondHeader;
import eng.enc.ly.LilypondParam;
import eng.enc.ly.LilypondPdfFormat;
import eng.enc.ly.LilypondScore;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import sys.Filename;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class MusedataBook extends Overview {
  final File file;
  final LilypondWriter lilypondWriter;
  final LilypondParam myExportOptions;

  public MusedataBook(File file, String string, LilypondParam exportOptions) throws Exception {
    this.file = file;
    LilypondHeader lilypondHeader = new LilypondHeader(null); // FIXME TPF
    lilypondHeader.title = string;
    lilypondWriter = new LilypondWriter(lilypondHeader);
    this.myExportOptions = exportOptions;
  }

  @Override
  public void beforeAll(int total) {
    setOpenWhenDone(); // selfie
  }

  @Override
  public void visit(Tag tag) {
    Score score = TagIO.read(tag);
    LilypondParam myExportSpec = new LilypondParam(score); // create default
    // myExportSpec.load(tag); //
    myExportOptions.partition = myExportSpec.partition; // only partition is used
    lilypondWriter.append(new LilypondScore(score, LilypondPdfFormat.LAYOUT, myExportOptions));
  }

  @Override
  protected void close() {
    try {
      lilypondWriter.toFile(file);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  @Override
  protected void openAction() {
    GlobalSwitch.open(new Filename(file).withExtension("pdf"));
  }
}
