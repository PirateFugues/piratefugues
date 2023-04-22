// code by jph
package usr.dat;

import java.util.LinkedList;
import java.util.List;

import tpf.eng.mus.Joint;
import tpf.eng.mus.Relation;
import tpf.eng.sca.KeySignature;

class JointFormat {
  public final List<String> myList = new LinkedList<>();

  public JointFormat(Joint myJoint) {
    for (Relation myRelation : myJoint.getList())
      myList.add(format(myRelation));
  }

  private static String format(Relation myRelation) {
    KeySignature myKeySignature = KeySignature.C;
    String myString = "";
    switch (myRelation.link) {
    case NADA:
      // ---
      break;
    case HOLD:
      myString += myKeySignature.chromaticScale().getTone(myRelation.integer0).toIvoryAccidentalUnicode();
      break;
    case LIVE:
      myString += "(" + myKeySignature.chromaticScale().getTone(myRelation.integer0).toIvoryAccidentalUnicode();
      break;
    case KILL:
      myString += myKeySignature.chromaticScale().getTone(myRelation.integer0).toIvoryAccidentalUnicode() + ")";
      break;
    case JUMP:
      myString += myKeySignature.chromaticScale().getTone(myRelation.integer0).toIvoryAccidentalUnicode();
      myString += "\u2192";
      myString += myKeySignature.chromaticScale().getTone(myRelation.integer0 + myRelation.integer1).toIvoryAccidentalUnicode();
      break;
    }
    return myString;
  }
}
