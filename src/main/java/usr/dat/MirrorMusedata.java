// code by jph
package usr.dat;

import java.io.File;

import tpf.dat.Musedatas;

/** duplicates database folder tree, useful for placing sheet music, etc. */
class MirrorMusedata {
  MirrorMusedata(File root) {
    File myDirectory = new File(root, "bach");
    myDirectory.mkdir();
    // Composer.byInitials("JSB").myList
    Musedatas.official().forEach(md -> {
      if (md.get1stPart().equals("Bach")) {
        // System.out.println(md.get1stPart());
        File myFile = new File(myDirectory, md.get2ndPart());
        String myString = md.getDescription(null);
        int beg = myString.indexOf("(BWV");
        int end = myString.indexOf(")");
        if (beg < end) {
          System.out.println(" -> " + myFile);
          // System.out.println(beg + " " + end);
          int dsh = myString.indexOf("-", beg);
          String myNew = null;
          try {
            if (0 < dsh) {
              int bwv0 = Integer.parseInt(myString.substring(beg + 5, dsh));
              int bwv1 = Integer.parseInt(myString.substring(dsh + 1, end));
              myNew = String.format("%04d-%04d_%s", bwv0, bwv1, md.get2ndPart());
            } else {
              int bwv0 = Integer.parseInt(myString.substring(beg + 5, end));
              // System.out.println(bwv0);
              myNew = String.format("%04d_%s", bwv0, md.get2ndPart());
            }
          } catch (Exception myException) {
            myException.printStackTrace();
          }
          if (myNew != null) {
            System.out.println(myNew);
            // myFile.renameTo(new File(myDirectory, myNew));
          }
        }
      }
    });
  }
}
