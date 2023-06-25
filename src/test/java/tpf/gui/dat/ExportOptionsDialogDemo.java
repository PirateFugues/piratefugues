// code by jph
package tpf.gui.dat;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;

enum ExportOptionsDialogDemo {
  ;
  public static void main(String[] args) {
    Tag tag = Tag.findByTitle("bwv0601");
    Score score = ScoreIO.read(tag);
    new ExportOptionsDialog(new ExportOptions(score), Encoding.MUSIC_XML.getExportParams(), "demo of dialog");
  }
}
