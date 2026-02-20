// code by jph
package usr.dat.ttf;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ch.alpine.bridge.io.HtmlUtf8;
import sys.mat.IntRange;
import sys.svg.SvgGlyph;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.gui.ttf.LilypondFont;
import tpf.gui.ttf.NotationFont;
import tpf.gui.ttf.NotationFonts;

/** only makes sense for Type == {@link LilypondFont} */
public class LilypondFontBrowser {
  final File root = ExportStatic.INSTANCE.massiveDumpOf(getClass());
  final List<LilypondFont> myList;

  public LilypondFontBrowser(List<LilypondFont> myList) throws IOException {
    this.myList = myList;
    // ---
    exportCharImages();
    glyphs();
  }

  private void exportCharImages() {
    for (NotationFont notationFont : myList) {
      SvgFontDump svgFontDump = new SvgFontDump(notationFont, 64);
      File dir = new File(root, notationFont.toString());
      dir.mkdir();
      svgFontDump.exportRange(dir, IntRange.positive(256 * 256));
    }
  }

  private void glyphs() throws IOException {
    File myIndex = new File(root, "index.html");
    HtmlUtf8.index(myIndex.toPath(), "LilyPond Fonts", "cols=\"130,*\"", "fontmenu.html", "fontmenu", "list_rests.html", "fontmain");
    // ---
    Map<String, HtmlUtf8> map = new LinkedHashMap<>();
    StringBuilder myStringSingle = new StringBuilder();
    {
      HtmlUtf8 htmlUtf8 = null;
      NotationFont emmentaler = NotationFonts.getDefault();
      for (String glyphName : emmentaler.svgFontIndex().getGlyphNameSet()) {
        String[] tags = glyphName.split("\\.");
        String myNext = tags[0];
        if (tags.length != 1) {
          if (!map.containsKey(myNext)) {
            String myItem = "list_" + myNext + ".html";
            try {
              htmlUtf8 = HtmlUtf8.page(new File(root, myItem).toPath());
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
            htmlUtf8.append("<h1>" + myNext + "</h1>\n");
            appendHead(htmlUtf8);
            map.put(myNext, htmlUtf8);
          }
          htmlUtf8 = map.get(myNext);
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("<tr><td>" + glyphName + "\n"); // .replace('.', ' ')
        for (NotationFont notationFont : myList) {
          SvgGlyph svgGlyph = notationFont.svgFontIndex().getGlyphName(glyphName); // .myChar;
          if (svgGlyph != null) {
            boolean show = true;
            if (!notationFont.equals(emmentaler)) {
              String d1 = emmentaler.svgFontIndex().getGlyphName(glyphName).d();
              String d2 = notationFont.svgFontIndex().getGlyphName(glyphName).d();
              show = d1 == null || !d1.equals(d2);
            }
            final String myHex = svgGlyph.toUnicodeHex().toLowerCase(); // for file consistency
            if (show) {
              stringBuilder.append("<td>");
              stringBuilder.append("<img src='" + notationFont + "/" + myHex + ".png" + "' title='" + myHex + "'>");
            } else {
              new File(root, notationFont + "/" + myHex + ".png").delete(); // image obsolete since emmentaler sufficient
              stringBuilder.append("<td bgcolor='#c0ffc0'>");
            }
          } else {
            stringBuilder.append("<td bgcolor='#ffa0a0'>");
          }
        }
        stringBuilder.append("</tr>\n");
        // ---
        if (tags.length == 1)
          myStringSingle.append(stringBuilder);
        else
          htmlUtf8.append(stringBuilder);
      }
    }
    for (HtmlUtf8 htmlUtf8 : map.values())
      appendTail(htmlUtf8);
    // ---
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, "fontmenu.html").toPath())) {
      for (String myNext : map.keySet()) {
        String myItem = "list_" + myNext + ".html";
        htmlUtf8.append("<a href='" + myItem + "' target='fontmain'>" + myNext + "</a><br/>\n");
      }
      htmlUtf8.append("<hr/>\n");
      htmlUtf8.append("<a href='singletons.html' target='fontmain'>singletons</a><br/>\n");
    }
    // ---
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, "singletons.html").toPath())) {
      appendHead(htmlUtf8);
      htmlUtf8.append(myStringSingle);
    }
    GlobalSwitch.open(myIndex); // TODO TPF location no good
  }

  private void appendHead(HtmlUtf8 htmlUtf8) {
    htmlUtf8.append("<table><tr>\n");
    htmlUtf8.append("<td bgcolor='#ffa0a0'>glyph not available\n");
    htmlUtf8.append("<td bgcolor='#c0ffc0'>glyph same as emmentaler\n");
    htmlUtf8.append("</table>\n");
    // ---
    htmlUtf8.append("<table>\n");
    appendHd(htmlUtf8);
  }

  private void appendTail(HtmlUtf8 htmlUtf8) {
    appendHd(htmlUtf8);
    htmlUtf8.append("</table>\n");
    htmlUtf8.close();
  }

  private void appendHd(HtmlUtf8 htmlUtf8) {
    htmlUtf8.append("<tr style=\"height:150px\" valign=\"bottom\"><td>\n");
    for (NotationFont myNotationFont : myList) {
      htmlUtf8.append("<td bgcolor='#f0f0f0'>\n");
      htmlUtf8.append(
          "<p style=\"writing-mode: tb-rl; -webkit-transform:rotate(-90deg); -moz-transform:rotate(-90deg); -o-transform: rotate(-90deg); -ms-transform:rotate(-90deg); transform: rotate(-90deg); white-space:nowrap; display:block; bottom:0; width:20px; height:20px;\">");
      htmlUtf8.append("\n" + myNotationFont + "</p>\n");
    }
    htmlUtf8.append("</tr>\n");
  }

  static void main() throws IOException {
    List<LilypondFont> list = NotationFonts.valuesLilypondFont();
    // myList = NotationFonts.valuesSmuflFont();
    try {
      list.add(new LilypondFont(new File(LocalStatic.INSTANCE.getBranch("notation-lilypond"), "incomplete/Gonville-20.all")));
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    // LilypondFontBrowser myLilypondFontBrowser =
    new LilypondFontBrowser(list);
  }
}
