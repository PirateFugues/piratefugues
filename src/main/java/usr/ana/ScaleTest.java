// code by jph
package usr.ana;

import tpf.eng.Diatone;
import tpf.eng.Tone;
import tpf.eng.dia.Hepta;
import tpf.eng.sca.DodecatonicScale;
import tpf.eng.sca.KeySignature;

public class ScaleTest {
  public static void main(String[] args) {
    DodecatonicScale.create(KeySignature.D.chromaticScale(), //
        Hepta.fromType(0).withModified(Diatone.e, -1)).printToneTable();
    System.out.println("---");
    {
      DodecatonicScale myDodecatonicScale = DodecatonicScale.create(KeySignature.C.chromaticScale(), //
          Hepta.fromType(0).withModified(Diatone.g, -1));
      Tone myTone = Tone.from(4, 1);
      System.out.println(myTone + " " + myDodecatonicScale.containsTone(myTone));
      myDodecatonicScale.printToneTable();
    }
  }
}
