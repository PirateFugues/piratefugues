// code by jph
package tpf.enc.adv;

import tpf.eng.KeyMode;
import tpf.eng.Tone;
import tpf.eng.mus.Clef;
import tpf.eng.mus.Dynamics;
import tpf.eng.mus.Ornament;

public class XmlMeta {
  public static Ornament fromXmlNotationOrnament(String token) {
    if (token.equalsIgnoreCase("inverted-mordent"))
      return Ornament.Prall;
    if (token.equalsIgnoreCase("mordent"))
      return Ornament.Mordent;
    if (token.equalsIgnoreCase("turn"))
      return Ornament.Turn;
    if (token.equalsIgnoreCase("inverted-turn"))
      return Ornament.ReverseTurn;
    if (token.equalsIgnoreCase("trill-mark"))
      return Ornament.DownTrill;
    return null;
  }

  public static String stepOf(Tone tone) {
    return tone.diatone.toString().toUpperCase();
  }

  public static Dynamics fromXmlDynamics(String token) {
    if (token.equals("fz") || token.equals("sf") || token.equals("sfz"))
      return Dynamics.f;
    try {
      return Dynamics.valueOf(token);
    } catch (Exception exception) {
      System.out.println("fail to convert to dynamics: " + token);
    }
    return null;
  }

  public static String toModeString(KeyMode keyMode) {
    final String string;
    switch (keyMode) {
    case Ionian:
      string = "major";
      break;
    case Aeolian:
      string = "minor";
      break;
    default:
      string = null;
      break;
    }
    return string == null //
        ? ""
        : "<mode>" + string + "</mode>";
  }

  public static String toClefString(Clef clef) {
    switch (clef) {
    case FRENCH:
      return "<clef><sign>G</sign><line>1</line></clef>";
    case TREBLE:
      return "<clef><sign>G</sign><line>2</line></clef>";
    case SOPRANO:
      return "<clef><sign>C</sign><line>1</line></clef>";
    case MEZZOSOPRANO:
      return "<clef><sign>C</sign><line>2</line></clef>";
    case ALTO:
      return "<clef><sign>C</sign><line>3</line></clef>";
    case TENOR:
      return "<clef><sign>C</sign><line>4</line></clef>";
    case BARITONE:
      return "<clef><sign>C</sign><line>5</line></clef>";
    case BASS:
      return "<clef><sign>F</sign><line>4</line></clef>";
    case SUBBASS:
      return "<clef><sign>F</sign><line>5</line></clef>";
    default:
      System.out.println(clef + " is not supported yet");
    }
    return "";
  }
}
