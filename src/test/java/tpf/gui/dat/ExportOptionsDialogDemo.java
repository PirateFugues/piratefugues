// code by jph
package tpf.gui.dat;

import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.swing.LookAndFeels;
import eng.enc.api.ExportOptions;
import eng.scr.Score;
import tpf.dat.Tag;
import tpf.dat.TagIO;

enum ExportOptionsDialogDemo {
  ;
  public static void main(String[] args) {
    Tag tag = Tag.findByTitle("bwv0601");
    Score score = TagIO.read(tag);
    ExportOptions exportOptions = new ExportOptions(score);
    LookAndFeels.LIGHT.updateComponentTreeUI();
    DialogFieldsEditor dialogFieldsEditor = DialogFieldsEditor.show(null, exportOptions, null);
    // new ExportOptionsDialog(new ExportOptions(score), Encoding.MUSIC_XML.getExportParams(), "demo of dialog");
  }
}
