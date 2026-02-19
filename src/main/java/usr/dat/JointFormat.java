// code by jph
package usr.dat;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Relation;

class JointFormat {
  public final List<String> myList = new LinkedList<>();

  public JointFormat(Joint myJoint) {
    for (Relation myRelation : myJoint.getList())
      myList.add(format(myRelation));
  }

  private static String format(Relation myRelation) {
    KeySignature keySignature = KeySignature.C;
    String myString = "";
    switch (myRelation.link) {
    case NADA:
      // ---
      break;
    case HOLD:
      myString += keySignature.dodecatonicScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode();
      break;
    case LIVE:
      myString += "(" + keySignature.dodecatonicScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode();
      break;
    case KILL:
      myString += keySignature.dodecatonicScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode() + ")";
      break;
    case JUMP:
      myString += keySignature.dodecatonicScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode();
      myString += "\u2192";
      myString += keySignature.dodecatonicScale().getTone(myRelation.integer0 + myRelation.integer1).diatoneAlter().toStringUnicode();
      break;
    }
    return myString;
  }
}
