// code by jph
package tpf.gui.ttf;

import java.awt.geom.Rectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import sys.gui.GlyphLayout2;
import sys.mat.IntRange;
import tpf.Local;
import tpf.LocalItem;
import tpf.gui.eng.HeadType;

public class NotationFonts {
  private static final Map<String, NotationFont> map = new LinkedHashMap<>();
  /** if Emmentaler exists then the font is first in list */
  private static final List<NotationFont> LIST = new LinkedList<>();

  private static List<File> getFilenames(File myDir) {
    return new ArrayList<>();
    // FIXME TPF
    // return Collections.emptyList();
    // return Stream.of(myDir.listFiles()) //
    // .filter(SvgFont::qualifies) //
    // .sorted() // inserted for linux
    // .collect(Collectors.toList());
  }

  static {
    final File myDirLilypond = new File(Local.getInstance().getFile(LocalItem.USER), "notation-lilypond");
    System.out.println(myDirLilypond);
    // TODO remove after next release
    {
      File file = new File(Local.getInstance().getFile(LocalItem.USER), "notation");
      if (file.exists()) {
        file.renameTo(myDirLilypond);
        System.out.println("renaming lilypond font folder...");
      }
    }
    // ---
    {
      for (File file : getFilenames(myDirLilypond))
        try {
          NotationFont notationFont = new LilypondFont(file);
          map.put(notationFont.toString(), notationFont);
        } catch (Exception exception) {
          exception.printStackTrace();
          System.out.println("skip font " + file);
        }
    }
    {
      for (File file : getFilenames(Local.getInstance().getBranch(LocalItem.USER, "notation-smufl")))
        try {
          NotationFont notationFont = new SmuflFont(file);
          map.put(notationFont.toString(), notationFont);
        } catch (Exception exception) {
          exception.printStackTrace();
          System.out.println("skip font " + file);
        }
    }
    // ---
    /** case-sensitive */
    final String Emmentaler = "Emmentaler";
    if (map.containsKey(Emmentaler))
      LIST.add(map.get(Emmentaler)); // put Emmentaler first in list
    // ---
    map.values().stream() //
        .filter(notationFont -> !notationFont.toString().equals(Emmentaler)) //
        .forEach(LIST::add);
  }

  public static List<NotationFont> values() {
    return Collections.unmodifiableList(LIST);
  }

  public static List<LilypondFont> valuesLilypondFont() {
    return NotationFonts.values().stream() //
        .filter(notationFont -> notationFont instanceof LilypondFont) //
        .map(notationFont -> (LilypondFont) notationFont) //
        .collect(Collectors.toList());
  }

  public static List<SmuflFont> valuesSmuflFont() {
    return NotationFonts.values().stream() //
        .filter(notationFont -> notationFont instanceof SmuflFont) //
        .map(SmuflFont.class::cast) //
        .collect(Collectors.toList());
  }

  /** @param string ignore case
   * @return */
  public static Optional<NotationFont> fromString(String string) {
    return LIST.stream() //
        .filter(notationFont -> notationFont.toString().equalsIgnoreCase(string)) //
        .findAny();
  }

  /** @return emmentaler, otherwise */
  @Deprecated
  public static NotationFont getDefault() {
    return null;
    // return LIST.get(0);
  }

  private static void correlations() {
    for (NotationFont notationFont : values()) {
      System.out.println(notationFont + "={");
      final int limit = 200;
      for (int size : new IntRange(1, limit + 1))
        if (size % 2 == 0) {
          Rectangle2D myRectangle2D = //
              GlyphLayout2.getBounds(notationFont.withSize(size), notationFont.modern_noteheads.get(HeadType.s0));
          System.out.print(String.format("{%d,%f,%f,%f,%f}", //
              size, //
              myRectangle2D.getX(), //
              myRectangle2D.getY(), //
              myRectangle2D.getWidth(), //
              myRectangle2D.getHeight() //
          ));
          if (size < limit)
            System.out.println(",");
        }
      System.out.println("};");
    }
    // SvgGlyph mySvgGlyph = myNotationFont.mySvgFontIndex.myGlyphMap.get("uniE530");
    // System.out.println(mySvgGlyph);
    for (NotationFont notationFont : values())
      System.out.println(notationFont);
  }
}
