// code by jph
package usr.dat;

import java.util.LinkedList;
import java.util.List;

import eng.Joint;
import eng.KeySignature;
import eng.Relation;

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
      myString += keySignature.chromaticScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode();
      break;
    case LIVE:
      myString += "(" + keySignature.chromaticScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode();
      break;
    case KILL:
      myString += keySignature.chromaticScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode() + ")";
      break;
    case JUMP:
      myString += keySignature.chromaticScale().getTone(myRelation.integer0).diatoneAlter().toStringUnicode();
      myString += "\u2192";
      myString += keySignature.chromaticScale().getTone(myRelation.integer0 + myRelation.integer1).diatoneAlter().toStringUnicode();
      break;
    }
    return myString;
  }
}
