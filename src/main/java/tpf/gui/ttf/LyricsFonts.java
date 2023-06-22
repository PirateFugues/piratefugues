// code by jph
package tpf.gui.ttf;

import java.awt.Font;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ch.alpine.tensor.RealScalar;

public class LyricsFonts {
  public static final List<String> extensions = Arrays.asList("ttf", "otf");
  public static final String java_sans_serif = "Java Sans Serif";
  public static final String java_serif = "Java Serif";
  private static final LyricsFont defaultFont = new LyricsFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10), java_sans_serif, RealScalar.ONE);
  private static final Map<String, LyricsFont> MAP = new LinkedHashMap<>();

  static void put(LyricsFont lyricsFont) {
    MAP.put(lyricsFont.toString(), lyricsFont);
  }

  static {
    put(defaultFont);
    put(new LyricsFont(new Font(Font.SERIF, Font.PLAIN, 10), java_serif, RealScalar.ONE));
    // ---
    // FIXME TPF
    // final File root = new File(Local.getInstance().getFile(LocalItem.USER), "lyricsfonts");
    // for (Filename filename : Filenames.listFiles(root, extensions))
    // try {
    // // Manager myManager = new Manager(myFilename.withExtension("properties"));
    // put(new LyricsFont( //
    // Font.createFont(Font.TRUETYPE_FONT, filename.file()), //
    // filename.title(), //
    // RealScalar.ONE
    // // myManager.getFloat("scale", 1)
    // ));
    // } catch (Exception exception) {
    // exception.printStackTrace();
    // }
  }

  public static List<LyricsFont> allValues() {
    return Collections.unmodifiableList(new ArrayList<>(MAP.values()));
  }

  /** @return first element in the list */
  public static LyricsFont getDefault() {
    return defaultFont;
  }

  /** @param string
   * @return never null */
  public static LyricsFont valueOf(String string) {
    if (MAP.containsKey(string))
      return MAP.get(string);
    return defaultFont;
  }
}
