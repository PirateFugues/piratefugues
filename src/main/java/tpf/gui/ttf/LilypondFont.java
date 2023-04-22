// code by jph
package tpf.gui.ttf;

import java.io.File;

import sys.Filename;
import tpf.eng.mus.Dynamics;
import tpf.eng.mus.Ornament;
import tpf.gui.GlobalSwitch;
import tpf.gui.eng.HeadType;

public class LilypondFont extends NotationFont {
  private final String title;

  public LilypondFont(File file) throws Exception {
    super(file);
    Filename filename = new Filename(file);
    int index = filename.title().indexOf('-');
    title = 0 < index ? filename.title().substring(0, index) : filename.title();
  }

  @Override
  protected String getGlyph(String string) {
    if (string == null)
      throw new RuntimeException();
    if (!svgFontIndex().hasGlyphName(string)) {
      if (!GlobalSwitch.incompleteFonts.isSelected())
        throw new RuntimeException("glyph-name unknown: " + string);
      return " ";
    }
    return svgFontIndex().getGlyphName(string).string;
  }

  @Override
  String glyphIdAccidental(int alter) {
    switch (alter) {
    case -2:
      return "accidentals.flatflat";
    case -1:
      return "accidentals.flat";
    case 0:
      return "accidentals.natural";
    case 1:
      return "accidentals.sharp";
    case 2:
      return "accidentals.doublesharp";
    }
    return null;
  }

  @Override
  String glyphIdDot() {
    return "dots.dot";
  }

  @Override
  String glyphIdModern(HeadType headType) {
    return "noteheads." + headType;
  }

  @Override
  String glyphIdModern(int flags, boolean up) {
    return "flags." + (up ? "u" : "d") + (2 + flags);
  }

  @Override
  String glyphIdMensur(HeadType myHeadType) {
    return "noteheads." + myHeadType + "neomensural";
  }

  @Override
  String glyphIdMensur(int flags, boolean up) {
    return "flags.mensural" + (up ? "u" : "d") + "1" + (2 + flags);
  }

  @Override
  String glyphId(Ornament ornament, boolean up) {
    switch (ornament) {
    case Prall:
    case Mordent:
    case PrallMordent:
    case Turn:
    case ReverseTurn:
    case UpPrall:
    case DownPrall:
    case UpMordent:
    case DownMordent:
      return "scripts." + ornament.toString().toLowerCase();
    // DownAcciaccatura UpAcciaccatura
    case DownTrill:
      return "scripts.trill";
    // UpTrill
    case Accent:
      return "scripts.sforzato";
    case Marcato:
    case Fermata:
      return "scripts." + (up ? "u" : "d") + ornament.toString().toLowerCase();
    default:
      return null;
    }
  }

  @Override
  public String getDynamicsString(Dynamics dynamics) {
    return dynamics.toString();
  }

  @Override
  protected String getTitle() {
    return title;
  }
}
