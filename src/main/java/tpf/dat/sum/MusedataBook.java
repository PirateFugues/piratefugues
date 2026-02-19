// code by jph
package tpf.dat.sum;

import java.io.File;

import ch.alpine.sonata.enc.ly.LilypondHeader;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.enc.ly.LilypondPdfFormat;
import ch.alpine.sonata.enc.ly.LilypondScore;
import ch.alpine.sonata.enc.ly.LilypondWriter;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.PathName;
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
    LilypondParam myExportSpec = new LilypondParam(); // create default
    // myExportSpec.load(tag); //
    // myExportOptions.partition = myExportSpec.partition; // only partition is used
    lilypondWriter.append(new LilypondScore(score, LilypondPdfFormat.LAYOUT, myExportOptions));
  }

  @Override
  protected void close() {
    try {
      lilypondWriter.toFile(file.toPath());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  @Override
  protected void openAction() {
    GlobalSwitch.open(PathName.of(file.toPath()).withExtension("pdf").toFile());
  }
}
