// code by jph
package usr.dat.sum;

import java.io.File;

import sys.Filename;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;

/** Careful! this renames files/folders */
/* package */ enum Stage2Repair {
  ;
  public static void main(String[] args) {
    Composer composer = TpfLocal.INSTANCE.composers.fromString("Haendel");
    for (Musedata musedata : composer.getList()) {
      System.out.println(musedata);
      for (Tag tag : musedata.getTagList()) {
        System.out.println(tag);
        try {
          // Score myScore =
          ScoreIO.read(tag);
        } catch (Exception exception) {
          System.out.println(tag.file);
          Filename filename = new Filename(tag.file);
          File dest = filename.withExtension(filename.extension() + "_");
          tag.file.renameTo(dest);
          // System.out.println(dest);
        }
      }
    }
  }
}
