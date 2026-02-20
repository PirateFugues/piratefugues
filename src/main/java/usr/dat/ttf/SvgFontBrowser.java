// code by jph
package usr.dat.ttf;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import ch.alpine.bridge.io.HtmlUtf8;
import sys.DesktopHelper;
import sys.mat.IntRange;
import sys.svg.SvgFont;
import tpf.cfg.ExportStatic;
import tpf.cfg.LocalStatic;
import tpf.gui.ttf.NotationFonts;

public class SvgFontBrowser<Type extends SvgFont> {
  final File root = ExportStatic.INSTANCE.massiveDumpOf(getClass());
  NavigableSet<Character> myNavigableSet = new TreeSet<>();
  final List<Type> myList;

  public SvgFontBrowser(List<Type> myList) throws IOException {
    this.myList = myList;
    // ---
    for (Type mySvgFont : myList) {
      SvgFontDump mySvgFontDump = new SvgFontDump(mySvgFont, 64);
      File myDir = new File(root, mySvgFont.toString());
      myDir.mkdir();
      myNavigableSet.addAll(mySvgFontDump.exportRange(myDir, IntRange.positive(256 * 256)));
    }
    // ---
    File myIndex = new File(root, "index.html");
    List<HtmlUtf8> myPages = new LinkedList<>();
    try (HtmlUtf8 myMenu = HtmlUtf8.page(new File(root, "fontmenu.html").toPath())) {
      // ---
      for (int page : IntRange.positive(256)) {
        int ofs = page * 256;
        Set<Character> mySet = myNavigableSet.subSet((char) ofs, true, (char) (ofs + 255), true);
        if (!mySet.isEmpty()) {
          HtmlUtf8 myHtmlUtf8 = writePage(page, mySet);
          myMenu.append("<a href='" + myHtmlUtf8.file().getName() + "' target='fontmain'>" + String.format("%02x00 ...", page) + "</a>\n");
          myMenu.append("<small>" + mySet.size() + "</small>\n");
          myMenu.append("<br/>\n");
          myPages.add(myHtmlUtf8);
        }
      }
    }
    {
      HtmlUtf8 myHtmlUtf8 = myPages.get(0);
      HtmlUtf8.index(myIndex.toPath(), "SvgFonts", "cols=\"130,*\"", "fontmenu.html", "fontmenu", myHtmlUtf8.file().getName(), "fontmain");
    }
    DesktopHelper.open(myIndex.toPath());
  }

  HtmlUtf8 writePage(int page, Set<Character> mySet) throws IOException {
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(new File(root, String.format("p%02x.html", page)).toPath())) {
      myHtmlUtf8.append("<table>\n");
      appendHd(myHtmlUtf8);
      for (char myChar : mySet) {
        myHtmlUtf8.append("<tr>\n");
        myHtmlUtf8.append("<td>" + String.format("%04x", (int) myChar) + "\n");
        for (Type mySvgFont : myList) {
          File myDir = new File(root, mySvgFont.toString());
          File myFile = new File(myDir, String.format("%04x.png", (int) myChar));
          if (myFile.exists()) {
            myHtmlUtf8.append("<td>\n");
            myHtmlUtf8.append("<img src='" + mySvgFont.toString() + "/" + myFile.getName() + "'>\n");
          } else {
            myHtmlUtf8.append("<td bgcolor='#ffa0a0'>");
          }
        }
      }
      appendHd(myHtmlUtf8);
      myHtmlUtf8.append("</table>\n");
      return myHtmlUtf8;
    }
  }

  private void appendHd(HtmlUtf8 myHtmlUtf8) {
    myHtmlUtf8.append("<tr style=\"height:150px\" valign=\"bottom\"><td>\n");
    for (SvgFont myNotationFont : myList) {
      myHtmlUtf8.append("<td bgcolor='#f0f0f0'>\n");
      myHtmlUtf8.append(
          "<p style=\"writing-mode: tb-rl; -webkit-transform:rotate(-90deg); -moz-transform:rotate(-90deg); -o-transform: rotate(-90deg); -ms-transform:rotate(-90deg); transform: rotate(-90deg); white-space:nowrap; display:block; bottom:0; width:20px; height:20px;\">");
      myHtmlUtf8.append("\n" + myNotationFont + "</p>\n");
    }
    myHtmlUtf8.append("</tr>\n");
  }

  static void main() throws IOException {
    List<SvgFont> myList = NotationFonts.valuesSmuflFont().stream().map(f -> (SvgFont) f).collect(Collectors.toList());
    try {
      myList.add(new SvgFont(new File(LocalStatic.INSTANCE.getBranch("notation-smufl"), "incomplete/Leipzig.all").toPath()));
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    new SvgFontBrowser<>(myList);
  }
}
