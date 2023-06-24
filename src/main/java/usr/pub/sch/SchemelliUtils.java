// code by jph
package usr.pub.sch;

import java.io.File;

import tpf.dat.Musedatas;
import tpf.dat.Tag;

enum SchemelliUtils {
  ;
  static void someFunc() {
    for (Tag tag : Musedatas.of("user_SchemellisSongs").getTagList()) {
      if (tag.title.startsWith("bwv")) {
        System.out.println(tag.file);
        File myFile = new File(tag.file.getParentFile(), "tow" + tag.file.getName().substring(3));
        System.out.println(myFile);
        tag.file.renameTo(myFile);
      }
    }
  }
}
