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
    Score myScore = ScoreIO.read(tag);
    new ExportOptionsDialog(new ExportOptions(myScore), Encoding.MUSIC_XML.getExportParams(), "demo of dialog");
  }
}
