// code by jph
package usr.pub.sch;

import java.io.File;

import sys.io.FileUtils;
import sys.mat.IntRange;
import tpf.cfg.GlobalPtr;
import tpf.utl.ext.Lilypond;

/** in order to recompile on linux */
public class SchemelliLilypond {
  File root = new File("/media/datahaki/data/TPF_projects/schemelli/lilypond_2015_08");
  File targ = new File("/media/datahaki/data/djtascha_de/schemellis-gesangbuch");

  public SchemelliLilypond() {
  }

  void compile(int index) {
    Lilypond myLilypond = new Lilypond(new File(root, String.format("sch0%d/sch0%d.ly", index, index)));
    myLilypond.png = true;
    myLilypond.pdf = true;
    myLilypond.compile(GlobalPtr.GLOBAL.lilypond.toString());
    try {
      {
        File src = new File(root, String.format("sch0%d/sch0%d.png", index, index));
        File dst = new File(targ, String.format("png/sch0%d.png", index));
        FileUtils.copyFileIfDifferent(src.toPath(), dst.toPath());
      }
      {
        File src = new File(root, String.format("sch0%d/sch0%d.pdf", index, index));
        File dst = new File(targ, String.format("pdf/sch0%d.pdf", index));
        FileUtils.copyFileIfDifferent(src.toPath(), dst.toPath());
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  public static void main(String[] args) {
    SchemelliLilypond mySchemelliLilypond = new SchemelliLilypond();
    new IntRange(439, 508).forEach(mySchemelliLilypond::compile);
  }
}
