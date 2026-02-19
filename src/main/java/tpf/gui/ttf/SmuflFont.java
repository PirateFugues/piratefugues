// code by jph
package tpf.gui.ttf;

import java.io.File;

import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Ornament;
import ch.alpine.tensor.ext.PathName;
import tpf.gui.eng.HeadType;

/** Standard music font layout
 * 
 * http://www.smufl.org/ */
public class SmuflFont extends NotationFont {
  private final String title;

  SmuflFont(File file) throws Exception {
    super(file);
    title = PathName.of(file.toPath()).title();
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
    case PRALL:
      return "\uE56C";
    case MORDENT:
      return "\uE56D";
    case PRALL_MORDENT:
      return "\uE5BD"; // 6D
    case TURN:
      return "\uE567";
    case REVERSE_TURN:
      return "\uE568";
    case UP_PRALL:
      return "\uE5B5";
    case DOWN_PRALL:
      return "\uE5B2";
    case UP_MORDENT:
      return "\uE5B8";
    case DOWN_MORDENT:
      return "\uE5C4";
    // DownAcciaccatura UpAcciaccatura
    case DOWN_TRILL:
      return "\uE566";
    // UpTrill
    case ACCENT:
      return up ? "\uE4A0" : "\uE4A1";
    case MARCATO:
      return up ? "\uE4AC" : "\uE4AD";
    case FERMATA:
      return up ? "\uE4C0" : "\uE4C1";
    default:
      break;
    }
    return null;
  }

  private static String glyphId(Dynamic dynamics) {
    switch (dynamics) {
    case PPP:
      return "\uE52A";
    case PP:
      return "\uE52B";
    case P:
      return "\uE520";
    case MP:
      return "\uE52C";
    case MF:
      return "\uE52D";
    case F:
      return "\uE522";
    case FF:
      return "\uE52F";
    case FFF:
      return "\uE530";
    }
    return null;
  }

  @Override
  public String getDynamicsString(Dynamic dynamics) {
    return getGlyph(glyphId(dynamics));
  }

  @Override
  protected String getTitle() {
    return title;
  }
}
