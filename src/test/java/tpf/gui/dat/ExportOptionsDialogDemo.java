// code by jph
package tpf.gui.dat;

import eng.enc.Encoding;
import eng.enc.api.ExportOptions;
import eng.scr.Score;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

enum ExportOptionsDialogDemo {
  ;
  public static void main(String[] args) {
    Tag tag = Tag.findByTitle("bwv0601");
    Score score = ScoreIO.read(tag);
    new ExportOptionsDialog(new ExportOptions(score), Encoding.MUSIC_XML.getExportParams(), "demo of dialog");
  }
}
