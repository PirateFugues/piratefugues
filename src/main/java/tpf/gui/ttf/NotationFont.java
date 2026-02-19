// code by jph
package tpf.gui.ttf;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import ch.alpine.sonata.Alter;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Ornament;
import ch.alpine.tensor.ext.PathName;
import sys.dat.Manager;
import sys.gui.GlyphLayout2;
import sys.mat.IntRange;
import sys.svg.SvgFont;
import tpf.gui.eng.HeadType;

public abstract class NotationFont extends SvgFont {
  /** for instance "Emmentaler" */
  public final String[] accidental;
  public final String neutral;
  public final String dot;
  // ---
  public final Map<HeadType, String> modern_noteheads = new EnumMap<>(HeadType.class);
  public final Map<HeadType, String> mensur_noteheads = new EnumMap<>(HeadType.class);
  public final Map<Integer, String> modern_flagup = new HashMap<>();
  public final Map<Integer, String> modern_flagdn = new HashMap<>();
  public final Map<Integer, String> mensur_flagup = new HashMap<>();
  public final Map<Integer, String> mensur_flagdn = new HashMap<>();
  // ---
  public final Map<Ornament, String> ornamentMapUp = new EnumMap<>(Ornament.class);
  public final Map<Ornament, String> ornamentMapDn = new EnumMap<>(Ornament.class);
  private double scale = 1;

  public NotationFont(File file) throws Exception {
    super(file.toPath());
    // ---
    {
      Manager manager = new Manager(PathName.of(file.toPath()).withExtension("properties"));
      if (!manager.containsKey("scale")) {
        manager.setProperty("scale", "" + 1);
        manager.manifest();
      }
      scale = manager.getDouble("scale", scale);
    }
    // ---
    accidental = new String[] { //
        // ---
        getGlyph(glyphIdAccidental(-2)), //
        getGlyph(glyphIdAccidental(-1)), //
        "", //
        getGlyph(glyphIdAccidental(1)), //
        getGlyph(glyphIdAccidental(2)) };
    // ---
    neutral = getGlyph(glyphIdAccidental(0));
    dot = getGlyph(glyphIdDot());
    // ---
    init_modern();
    init_mensur();
    // ---
    for (Ornament ornament : Ornament.values()) {
      if (glyphId(ornament, true) != null)
        ornamentMapUp.put(ornament, getGlyph(glyphId(ornament, true)));
      if (glyphId(ornament, false) != null)
        ornamentMapDn.put(ornament, getGlyph(glyphId(ornament, false)));
    }
    // ---
    for (Dynamic dynamics : Dynamic.values())
      getDynamicsString(dynamics);
  }

  abstract String glyphIdAccidental(int alter);

  abstract String glyphIdDot();

  abstract String glyphIdModern(HeadType headType);

  abstract String glyphIdModern(int flags, boolean up);

  abstract String glyphIdMensur(HeadType headType);

  abstract String glyphIdMensur(int flags, boolean up);

  abstract String glyphId(Ornament ornament, boolean up);

  public abstract String getDynamicsString(Dynamic dynamics);

  private final void init_modern() {
    for (HeadType headType : HeadType.values())
      modern_noteheads.put(headType, getGlyph(glyphIdModern(headType)));
    // ---
    for (int flags : new IntRange(1, 6)) {
      modern_flagup.put(flags, getGlyph(glyphIdModern(flags, true)));
      modern_flagdn.put(flags, getGlyph(glyphIdModern(flags, false)));
    }
  }

  private final void init_mensur() {
    for (HeadType headType : HeadType.values())
      mensur_noteheads.put(headType, getGlyph(glyphIdMensur(headType))); // "mensural"
    // ---
    for (int flags : new IntRange(1, 5)) {
      mensur_flagup.put(flags, getGlyph(glyphIdMensur(flags, true)));
      mensur_flagdn.put(flags, getGlyph(glyphIdMensur(flags, false)));
    }
  }

  /** used during initialization to ensure that characters are well-defined
   * 
   * @param myString for instance uniE52C
   * @return */
  protected abstract String getGlyph(String string);

  public final boolean canRender(Ornament ornament) {
    return ornamentMapUp.containsKey(ornament) //
        && ornamentMapDn.containsKey(ornament);
  }

  public String getGlyph(Ornament ornament, boolean up) {
    return up ? ornamentMapUp.get(ornament) : ornamentMapDn.get(ornament);
  }

  /** font size and glyph height are linear
   * 
   * @param height in pixels, for instance ivory_unit
   * @return unknown in equation probe/height == unknown/pixel */
  public final float getSizeForNotehead(double height) {
    final float probe = 200f;
    Rectangle2D rectangle2D = GlyphLayout2.getBounds(withSize(probe), modern_noteheads.get(HeadType.s0));
    return (float) (height * scale * probe / rectangle2D.getHeight());
  }

  public final String getAccidental(Alter alter) {
    return accidental[alter.ordinal()];
  }

  protected abstract String getTitle();

  @Override
  public final String toString() {
    return getTitle();
  }
}
