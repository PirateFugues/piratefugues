// code by jph
package tpf.gui.dat;

import java.io.File;

import javax.swing.JOptionPane;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.seq.MidiListings;
import ch.alpine.tensor.ext.PathName;
import tpf.dat.Tag;

public abstract class TagImportDialog extends ImportDialog {
  @Override
  public final void openFileAction(File file) {
    try {
      Encoding encoding = Encodings.INSTANCE.getEncoding(file.toPath()).filter(Encoding::isImportable).orElseThrow();
      if (encoding.equals(Encoding.MIDI))
        MidiListings.defaultExportHtml(file.toPath());
      // ---
      Score score = ScoreIO.read(encoding, file.toPath());
      CreateDialog createDialog = new CreateDialog("Import to ...");
      createDialog.setTitle(FriendlyFormat.sanitize(PathName.of(file.toPath()).title()), true);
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
