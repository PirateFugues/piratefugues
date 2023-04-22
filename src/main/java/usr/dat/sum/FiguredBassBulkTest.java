// code by jph
package usr.dat.sum;

import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;

class FiguredBassBulkTest {
  public static void main(String[] args) {
    Canon myCanon = Canon.load("FormatStage2");
    // myCanon = Canon.load("FormatMusedata");
    // System.out.println(myCanon);
    for (Musedata myMusedata : myCanon.musedataSet) {
      if (myMusedata.toString().startsWith("Corelli_Sonatas")) { // TODO remove
        for (Tag myTag : myMusedata.getTagList()) {
          if (myTag.getEncoding().equals(Encoding.STAGE2)) {
            System.out.println(" " + myTag);
            try {
              ScoreIO.read(myTag);
            } catch (Exception myException) {
              myException.printStackTrace();
            }
          }
        }
      }
    }
    // ---
    System.out.println("---");
  }
}
