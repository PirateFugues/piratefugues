// code by jph
package tpf.gui.ttf;

import java.awt.Font;
import java.awt.font.TextAttribute;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Map;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import sys.gui.GlyphLayout2;

// @XmlJavaTypeAdapter(LyricsFontAdapter.class) // required by {@link DesignTheme}
@ReflectionMarker
public final class LyricsFont {
  public Font font;
  public String string;
  public Scalar scale;

  /** @param font
   * @param string
   * @param scale factor close to 1.0f */
  public LyricsFont(Font font, String string, Scalar scale) {
    this.font = font;
    this.string = string;
    this.scale = scale;
  }

  public final Font withSize(float size) {
    Map<TextAttribute, Object> map = new HashMap<>();
    map.put(TextAttribute.SIZE, size);
    return font.deriveFont(map);
  }

  public Font deriveFont(int style, float size) {
    return font.deriveFont(style, size);
  }

  public final float getSizeForE(double height) {
    final float probe = 200f;
    Rectangle2D rectangle2D = GlyphLayout2.getBounds(withSize(probe), "e");
    return (float) (height * scale.number().floatValue() * probe / rectangle2D.getHeight());
  }

  @Override
  public String toString() {
    return string;
  }
}
