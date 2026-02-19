// code by jph
package tpf.gui.ttf;

import java.io.File;

import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Ornament;
import ch.alpine.tensor.ext.PathName;
import tpf.cfg.GlobalSwitch;
import tpf.gui.eng.HeadType;

public class LilypondFont extends NotationFont {
  private final String title;

  public LilypondFont(File file) throws Exception {
    super(file);
    PathName filename = PathName.of(file.toPath());
    int index = filename.title().indexOf('-');
    title = 0 < index ? filename.title().substring(0, index) : filename.title();
  }

  @Override
  protected String getGlyph(String string) {
    if (string == null)
      throw new RuntimeException();
    if (!svgFontIndex().hasGlyphName(string)) {
      if (!GlobalSwitch.GLOBAL.incompleteFonts)
        throw new RuntimeException("glyph-name unknown: " + string);
      return " ";
    }
    return svgFontIndex().getGlyphName(string).string();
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
    case PRALL:
    case MORDENT:
    case PRALL_MORDENT:
    case TURN:
    case REVERSE_TURN:
    case UP_PRALL:
    case DOWN_PRALL:
    case UP_MORDENT:
    case DOWN_MORDENT:
      return "scripts." + ornament.toString().toLowerCase();
    // DownAcciaccatura UpAcciaccatura
    case DOWN_TRILL:
      return "scripts.trill";
    // UpTrill
    case ACCENT:
      return "scripts.sforzato";
    case MARCATO:
    case FERMATA:
      return "scripts." + (up ? "u" : "d") + ornament.toString().toLowerCase();
    default:
      return null;
    }
  }

  @Override
  public String getDynamicsString(Dynamic dynamics) {
    return dynamics.toString();
  }

  @Override
  protected String getTitle() {
    return title;
  }
}
