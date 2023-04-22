// code by jph
package tpf.eng.mod;

import java.awt.Color;
import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;

import ch.alpine.tensor.img.Hue;
import sys.Manager;
import sys.col.HuePalette;
import tpf.eng.mus.Attributes;
import tpf.eng.sub.StringSubscriber;
import tpf.eng.sub.SubscriberList;
import tpf.gui.DesignTheme;
import tpf.gui.TicksRange;
import tpf.gui.eng.AbstractNotation;
import tpf.gui.eng.BeamType;
import tpf.gui.eng.NoteFlavor;
import tpf.gui.img.StaffTerminator;
import tpf.gui.img.StaffTerminators;
import tpf.gui.ttf.LyricsFont;
import tpf.gui.ttf.LyricsFonts;
import tpf.gui.ttf.NotationFont;
import tpf.gui.ttf.NotationFonts;
import tpf.plg.edt.BundleInfo;
import tpf.plg.edt.NoteEditor;

public class DisplayConfiguration {
  public static final int COLOR_MAX = 10;
  private static final double hsvIncr = 1 / (double) COLOR_MAX;
  // ---
  public int blank = 0;
  public NoteEditor noteEditor = NoteEditor.NONE;
  public boolean extension; // for tangents extension
  public BundleInfo bundleInfo = BundleInfo.NONE;
  public AbstractNotation abstractNotation = AbstractNotation.getDefault();
  public NoteFlavor noteFlavor = NoteFlavor.MODERN;
  public BeamType beamType = BeamType.LINEAR;
  public NotationFont notationFont = NotationFonts.getDefault();
  public int notationFontSize = 32;
  public LyricsFont lyricsFont = LyricsFonts.getDefault();
  // public int lyricsMagnify = 0;
  public int beamDepth = 1;
  public int stemHeight = 6;
  public int beamSlopeDamping = 5;
  public StaffTerminator staffTerminator = StaffTerminators.getDefault();
  /** if value of redline_ticks is negative, no additional drawing occurs */
  public transient double redline_ticks = -1; // for search results
  public transient TicksRange matchRange = null;
  public int colorOffset = 0;
  public int colorSaturation = COLOR_MAX;
  public int colorValue = 8;
  public int colorGradient = 6;
  // ---
  public HuePalette palette = HuePalette.LUMA; // ColorDataLists._250.cyclic();
  public final SubscriberList<StringSubscriber> stringSubscribers = new SubscriberList<>();
  private Deque<String> deque = new ConcurrentLinkedDeque<>(); // to show in frame title

  public DisplayConfiguration(Manager manager) {
    final String myKey = "DisplayConfiguration.";
    blank = manager.getInteger(myKey + "blank", blank);
    extension = manager.getBoolean(myKey + "extension", true);
    try {
      noteEditor = NoteEditor.valueOf(manager.getString(myKey + "NoteEditor", "" + noteEditor));
      abstractNotation = AbstractNotation.valueOf(manager.getString(myKey + "AbstractNotation", ""));
      noteFlavor = NoteFlavor.valueOf(manager.getString(myKey + "renderType", "" + noteFlavor));
      beamType = BeamType.valueOf(manager.getString(myKey + "beamType", "" + beamType));
      bundleInfo = BundleInfo.valueOf(manager.getString(myKey + "bundleInfo", "" + bundleInfo));
      lyricsFont = LyricsFonts.valueOf(manager.getString(myKey + "lyricsFont", LyricsFonts.getDefault().toString()));
      staffTerminator = StaffTerminators.valueOfSafe(manager.getString(myKey + "staffTerminator", "none"));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    beamDepth = manager.getInteger(myKey + "beamDepth", beamDepth);
    stemHeight = manager.getInteger(myKey + "stemHeight", stemHeight);
    beamSlopeDamping = manager.getInteger(myKey + "beamSlopeDamping", beamSlopeDamping);
    colorSaturation = manager.getInteger(myKey + "colorSaturation", colorSaturation);
    colorValue = manager.getInteger(myKey + "colorValue", colorValue);
  }

  public void fromDesignTheme(DesignTheme designTheme) {
    abstractNotation = designTheme.abstractNotation;
    noteFlavor = designTheme.noteFlavor;
    beamType = designTheme.beamType;
    lyricsFont = designTheme.lyricsFont;
    beamSlopeDamping = designTheme.beamSlopeDamping;
  }

  public void manifest(Manager myManager) {
    final String myKey = "DisplayConfiguration.";
    myManager.setProperty(myKey + "blank", "" + blank);
    myManager.setProperty(myKey + "extension", "" + extension);
    // ---
    myManager.setProperty(myKey + "NoteEditor", "" + noteEditor);
    myManager.setProperty(myKey + "AbstractNotation", "" + abstractNotation);
    myManager.setProperty(myKey + "renderType", "" + noteFlavor);
    myManager.setProperty(myKey + "beamType", "" + beamType);
    myManager.setProperty(myKey + "bundleInfo", "" + bundleInfo);
    myManager.setProperty(myKey + "lyricsFont", "" + lyricsFont);
    myManager.setProperty(myKey + "staffTerminator", "" + staffTerminator);
    // ---
    myManager.setProperty(myKey + "beamDepth", "" + beamDepth);
    myManager.setProperty(myKey + "stemHeight", "" + stemHeight);
    myManager.setProperty(myKey + "beamSlopeDamping", "" + beamSlopeDamping);
    myManager.setProperty(myKey + "colorSaturation", "" + colorSaturation);
    myManager.setProperty(myKey + "colorValue", "" + colorValue);
  }

  // for gray scale use: new Attributes()
  public Color getColor(Attributes attributes, double s, double v, double a) {
    double hsv_s = colorSaturation * hsvIncr;
    double hsv_v = colorValue * hsvIncr;
    if (attributes.isAppended()) {
      return palette.getColor(colorOffset + attributes.getIndex(), s * hsv_s, v * hsv_v, a);
    }
    return Hue.of(0, 0, 0.5 * (1 - s * hsv_s + v * hsv_v), a);
  }

  public Color getColor(int index, double s, double v, double a) {
    double hsv_s = colorSaturation * hsvIncr;
    double hsv_v = colorValue * hsvIncr;
    return palette.getColor(colorOffset + index, s * hsv_s, v * hsv_v, a);
  }

  public Color getColorCyclic(int index, double s, double v, double a) {
    double hsv_s = colorSaturation * hsvIncr;
    double hsv_v = colorValue * hsvIncr;
    return palette.getColor(colorOffset + index, Math.min(s * hsv_s, 1), Math.min(v * hsv_v, 1), a);
  }

  public Color getColorHue(double h, double s, double v, double a) { // STILL UNDER EVALUATION
    double hsv_s = colorSaturation * hsvIncr;
    double hsv_v = colorValue * hsvIncr;
    return Hue.of(h, s * hsv_s, v * hsv_v, a); //
  }

  String getDequeString() {
    String myTitle = deque.toString();
    return myTitle.substring(1, myTitle.length() - 1);
  }

  public void flashString(String string) {
    deque.add(string);
    String title = getDequeString();
    stringSubscribers.forEach(stringSubscriber -> stringSubscriber.putString(title));
    new Thread(new Runnable() {
      @Override
      public void run() {
        try {
          Thread.sleep(1600);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
        deque.poll();
        String myTitle = getDequeString();
        stringSubscribers.forEach(stringSubscriber -> stringSubscriber.putString(myTitle));
      }
    }).start();
  }
}
