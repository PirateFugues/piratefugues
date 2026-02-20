// code by jph
package tpf.dat.can;

import java.io.File;
import java.io.IOException;
import java.util.List;

import ch.alpine.bridge.io.HtmlUtf8;
import tpf.cfg.ExportStatic;
import tpf.dat.Musedata;

/** produces html page with canon contents */
public class CanonListing {
  private File root = ExportStatic.INSTANCE.dumpOf(getClass());
  public final File file;

  public CanonListing(List<Canon> list) throws IOException {
    file = new File(root, "index.html");
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(file.toPath())) {
      htmlUtf8.append("<table border=1>");
      for (Canon myCanon : list) {
        htmlUtf8.append("<tr>\n");
        htmlUtf8.append("<td valign='top'><b>" + myCanon.string + "</b>\n");
        htmlUtf8.append("<td><small>\n");
        for (Musedata myMusedata : myCanon.musedataSet) {
          htmlUtf8.append(myMusedata + "<br/>\n");
        }
        htmlUtf8.append("</small>\n");
        htmlUtf8.append("</tr>\n");
      }
      htmlUtf8.append("</table>");
    }
  }
}
