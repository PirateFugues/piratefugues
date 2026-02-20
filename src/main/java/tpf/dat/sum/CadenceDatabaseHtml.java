// code by jph
package tpf.dat.sum;

import java.io.File;
import java.io.IOException;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.KeyMode;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.dat.cad.CadenceDatabase;
import tpf.dat.cad.CadenceSheaf;

public class CadenceDatabaseHtml {
  final File myFile;

  public CadenceDatabaseHtml(CadenceDatabase cadenceDatabase) throws IOException {
    final File root = ExportStatic.INSTANCE.dumpOf(cadenceDatabase.getClass());
    myFile = new File(root, "index.html");
    HtmlUtf8.index(myFile.toPath(), getClass().getSimpleName(), "cols=\"100,*\"", "modes.html", "modes", KeyMode.IONIAN.toString() + "/index.html", "list");
    try (HtmlUtf8 menuUtf8 = HtmlUtf8.page(new File(root, "modes.html").toPath())) {
      menuUtf8.append("<h1>Mode</h1>\n");
      menuUtf8.append("<table>");
      for (KeyMode keyMode : KeyMode.values()) {
        CadenceSheaf cadenceSheaf = cadenceDatabase.of(keyMode);
        File directory = new File(root, keyMode.toString());
        directory.mkdir();
        new CadenceSheafHtml(directory, cadenceSheaf);
        menuUtf8.append("<tr><td><a href='" + keyMode + "/index.html' target='list'>" + keyMode + "</a></tr>\n");
      }
      menuUtf8.append("</table>");
    }
  }

  public void openAction() {
    GlobalSwitch.open(myFile); // probably shouldn't bypass
  }
}
