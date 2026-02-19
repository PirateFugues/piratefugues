// code by jph
package tpf.dat;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.swing.JOptionPane;
import javax.swing.TransferHandler;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;
import ch.alpine.sonata.scr.Score;
import tpf.HcSvntDracones;
import tpf.eng.mod.TagModel;
import tpf.gui.dat.TagImportDialog;
import tpf.prj.bas.Condition;

/** for drag and drop operation */
public class TransferHandlerImport extends TransferHandler {
  static boolean isValid(List<File> list) {
    return list.size() == 1 //
        && Encodings.INSTANCE.getEncoding(list.get(0).toPath()).filter(Encoding::isImportable).isPresent();
  }

  private static void errorMessage() {
    JOptionPane.showMessageDialog(null, //
        "Too many files, or\nformat not supported.", //
        "Failure of transfer", JOptionPane.ERROR_MESSAGE);
  }

  @Override
  public boolean canImport(TransferSupport transferSupport) {
    return transferSupport.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
  }

  @Override
  public boolean importData(TransferSupport transferSupport) {
    Transferable transferable = transferSupport.getTransferable();
    try {
      @SuppressWarnings("unchecked")
      List<File> list = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
      if (isValid(list)) {
        File file = list.get(0);
        Optional<Tag> optional = Tag.from(file);
        Tag tag = null;
        if (optional.isPresent())
          tag = optional.get();
        if (Objects.nonNull(tag))
          HcSvntDracones.standardFrames(TagModel.create(tag, TagIO.read(tag), Condition.scoremodelDefault));
        else {
          TagImportDialog tagImportDialog = new TagImportDialog() {
            @Override
            public void openTagAction(Tag tag, Score score) {
              try {
                HcSvntDracones.standardFrames(TagModel.create(tag, score, Condition.scoremodelDefault));
              } catch (IOException e) {
                // TODO TPF Auto-generated catch block
                e.printStackTrace();
              }
            }
          };
          tagImportDialog.openFileAction(file);
        }
        return true;
      }
      errorMessage();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return false;
  }
}
