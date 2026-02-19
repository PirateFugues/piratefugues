// code by jph
package usr.dat.sum;

import java.io.File;

import ch.alpine.tensor.ext.PathName;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TagIO;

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
          TagIO.read(tag);
        } catch (Exception exception) {
          System.out.println(tag.file);
          PathName filename = PathName.of(tag.file.toPath());
          File dest = filename.withExtension(filename.extension() + "_").toFile();
          tag.file.renameTo(dest);
          // System.out.println(dest);
        }
      }
    }
  }
}
