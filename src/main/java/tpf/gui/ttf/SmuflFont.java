// code by jph
package tpf.gui.ttf;

import java.io.File;

import sys.Filename;
import tpf.eng.mus.Dynamics;
import tpf.eng.mus.Ornament;
import tpf.gui.eng.HeadType;

/** Standard music font layout
 * 
 * http://www.smufl.org/ */
public class SmuflFont extends NotationFont {
  private final String title;

  SmuflFont(File file) throws Exception {
    super(file);
    title = new Filename(file).title();
  }

  @Override
  protected final String getGlyph(String string) {
    if (string == null)
      throw new RuntimeException();
    return string;
  }

  @Override
  String glyphIdAccidental(int alter) {
    switch (alter) {
    case -2:
      return "\uE264";
    case -1:
      return "\uE260";
    case 0:
      return "\uE261";
    case 1:
      return "\uE262";
    case 2:
      return "\uE263";
    }
    return null;
  }

  @Override
  String glyphIdDot() {
    return "\uE1FC";
  }

  @Override
  String glyphIdModern(HeadType headType) {
    switch (headType) {
    case s2:
      return "\uE0A4";
    case s1:
      return "\uE0A3";
    case s0:
      return "\uE0A2";
    case sM1:
      return "\uE0A0";
    }
    return null;
  }

  @Override
  String glyphIdModern(int flags, boolean up) {
    return "" + (char) ('\uE240' + 2 * (flags - 1) + (up ? 0 : 1));
  }

  @Override
  String glyphIdMensur(HeadType headType) {
    switch (headType) {
    case s2:
      return "\uE0DB";
    case s1:
      return "\uE0D9";
    case s0:
      return "\uE0DA";
    case sM1:
      return "\uE0D7";
    }
    return null;
  }

  @Override
  String glyphIdMensur(int flags, boolean up) {
    if (flags < 3)
      return "" + (char) ('\uE949' + 2 * (flags - 1) + (up ? 0 : 1));
    return glyphIdModern(flags, up);
  }

  @Override
  String glyphId(Ornament ornament, boolean up) {
    switch (ornament) {
    case Prall:
      return "\uE56C";
    case Mordent:
      return "\uE56D";
    case PrallMordent:
      return "\uE5BD"; // 6D
    case Turn:
      return "\uE567";
    case ReverseTurn:
      return "\uE568";
    case UpPrall:
      return "\uE5B5";
    case DownPrall:
      return "\uE5B2";
    case UpMordent:
      return "\uE5B8";
    case DownMordent:
      return "\uE5C4";
    // DownAcciaccatura UpAcciaccatura
    case DownTrill:
      return "\uE566";
    // UpTrill
    case Accent:
      return up ? "\uE4A0" : "\uE4A1";
    case Marcato:
      return up ? "\uE4AC" : "\uE4AD";
    case Fermata:
      return up ? "\uE4C0" : "\uE4C1";
    default:
      break;
    }
    return null;
  }

  private static String glyphId(Dynamics dynamics) {
    switch (dynamics) {
    case ppp:
      return "\uE52A";
    case pp:
      return "\uE52B";
    case p:
      return "\uE520";
    case mp:
      return "\uE52C";
    case mf:
      return "\uE52D";
    case f:
      return "\uE522";
    case ff:
      return "\uE52F";
    case fff:
      return "\uE530";
    }
    return null;
  }

  @Override
  public String getDynamicsString(Dynamics dynamics) {
    return getGlyph(glyphId(dynamics));
  }

  @Override
  protected String getTitle() {
    return title;
  }
}
