// code by jph
package tpf.gui;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

// import javax.xml.bind.annotation.adapters.XmlAdapter;

import tpf.gui.eng.AbstractNotation;
import tpf.gui.eng.BeamType;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.ttf.LyricsFont;

/** stored and retrieved in {@link DesignThemes}
 * through {@link XmlAdapter} mechanism */
@ReflectionMarker
public class DesignTheme {
  public String string = "untitled";
  // ---
  public AbstractNotation abstractNotation;
  public NoteFlavor noteFlavor = NoteFlavor.MODERN;
  public BeamType beamType = BeamType.LINEAR;
  public LyricsFont lyricsFont;
  public int beamSlopeDamping = 5;

  public String toGuiString() {
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append("\u3000Engine: " + abstractNotation + '\n');
    stringBuilder.append("\u3000NoteFlavor: " + noteFlavor + '\n');
    stringBuilder.append("\u3000BeamType: " + beamType + '\n');
    stringBuilder.append("\u3000LyricsFont: " + lyricsFont + '\n');
    stringBuilder.append("\u3000BeamSlope: " + beamSlopeDamping + '\n');
    return stringBuilder.toString();
  }

  @Override
  public String toString() {
    return string;
  }
}
