// code by jph
package tpf.gui;

import tpf.ThePirateFugues;
import tpf.gui.eng.AbstractNotation;
import tpf.gui.eng.BeamType;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.ttf.LyricsFonts;
import tpf.gui.ttf.NotationFont;
import tpf.gui.ttf.NotationFonts;
import tpf.utl.ext.Lilypond;

public class DesignThemeBuilder {
  private static void tpf() {
    DesignTheme designTheme = new DesignTheme();
    designTheme.string = "" + ThePirateFugues.class.getSimpleName();
    designTheme.abstractNotation = AbstractNotation.getDefault();
    designTheme.beamType = BeamType.BEZIER;
    designTheme.beamSlopeDamping = 5;
    designTheme.lyricsFont = LyricsFonts.getDefault();
    DesignThemes.write(designTheme);
  }

  private static void renaissance() {
    DesignTheme designTheme = new DesignTheme();
    designTheme.string = "Renaissance";
    designTheme.abstractNotation = AbstractNotation.getDefault();
    designTheme.noteFlavor = NoteFlavor.MENSUR;
    designTheme.beamType = BeamType.SINGLE;
    designTheme.beamSlopeDamping = 5;
    designTheme.lyricsFont = LyricsFonts.valueOf("Breitkopf Fraktur");
    DesignThemes.write(designTheme);
  }

  private static void lilypond() {
    DesignTheme designTheme = new DesignTheme();
    designTheme.string = "" + Lilypond.class.getSimpleName();
    designTheme.abstractNotation = AbstractNotation.valueOf("Emmentaler");
    designTheme.beamSlopeDamping = 2;
    designTheme.lyricsFont = LyricsFonts.valueOf("Java Serif");
    DesignThemes.write(designTheme);
  }

  public static void manifestAll() {
    tpf();
    renaissance();
    lilypond();
  }

  private static void redoFontThemes() {
    for (NotationFont notationFont : NotationFonts.allValues()) {
      DesignTheme designTheme = new DesignTheme();
      designTheme.string = notationFont.toString();
      designTheme.abstractNotation = AbstractNotation.valueOf(notationFont.toString());
      designTheme.noteFlavor = NoteFlavor.MODERN;
      designTheme.beamType = BeamType.LINEAR;
      designTheme.beamSlopeDamping = 5;
      designTheme.lyricsFont = LyricsFonts.valueOf("Java Serif");
      DesignThemes.write(designTheme);
    }
  }
}
