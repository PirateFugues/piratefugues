// code by jph
package usr.pub.sch;

import java.io.File;

import tpf.dat.Musedatas;
import tpf.dat.Tag;

enum SchemelliUtils {
  ;
  static void someFunc() {
    for (Tag myTag : Musedatas.of("user_SchemellisSongs").getTagList()) {
      if (myTag.title.startsWith("bwv")) {
        System.out.println(myTag.file);
        File myFile = new File(myTag.file.getParentFile(), "tow" + myTag.file.getName().substring(3));
        System.out.println(myFile);
        myTag.file.renameTo(myFile);
      }
    }
  }
}
