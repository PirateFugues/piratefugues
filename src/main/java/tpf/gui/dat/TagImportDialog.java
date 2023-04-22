// code by jph
package tpf.gui.dat;

import java.io.File;

import javax.swing.JOptionPane;

import sys.Filename;
import tpf.dat.ImportFileFilter;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;
import tpf.mid.seq.MidiListings;

public abstract class TagImportDialog extends ImportDialog {
  @Override
  public final void openFileAction(File file) {
    try {
      Encoding encoding = ImportFileFilter.getEncoding(file);
      if (encoding.equals(Encoding.MIDI))
        MidiListings.defaultExportHtml(file);
      // ---
      Score score = ScoreIO.read(encoding, file);
      CreateDialog createDialog = new CreateDialog("Import to ...");
      createDialog.setTitle(ScoreIO.reduce(new Filename(file).title()), true);
      createDialog.setVoices(score.voices(), false);
      if (createDialog.showBlocking()) {
        Tag tag = createDialog.touchScore(score);
        openTagAction(tag, score);
      }
    } catch (Exception exception) {
      exception.printStackTrace();
      JOptionPane.showMessageDialog(null, //
          exception.getMessage(), //
          "Failure of import", JOptionPane.ERROR_MESSAGE);
    }
  }

  public abstract void openTagAction(Tag tag, Score score);
}
