// code by jph
package usr.dat.sum;

import ch.alpine.sonata.enc.Encoding;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.can.Canon;

class FiguredBassBulkTest {
  public static void main(String[] args) {
    Canon myCanon = Canon.load("FormatStage2");
    // myCanon = Canon.load("FormatMusedata");
    // System.out.println(myCanon);
    for (Musedata myMusedata : myCanon.musedataSet) {
      if (myMusedata.toString().startsWith("Corelli_Sonatas")) { // TODO TPF remove
        for (Tag tag : myMusedata.getTagList()) {
          if (tag.getEncoding().equals(Encoding.STAGE2)) {
            System.out.println(" " + tag);
            try {
              TagIO.read(tag);
            } catch (Exception exception) {
              exception.printStackTrace();
            }
          }
        }
      }
    }
    // ---
    System.out.println("---");
  }
}
