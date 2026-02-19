// code by jph
package tpf.dat.sum;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.tri.ChromaticFormat;
import ch.alpine.sonata.tri.ChromaticUnicode;
import ch.alpine.sonata.tri.EnglishChords;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.tri.TriadTransition;
import ch.alpine.sonata.tri.VerbatimFormat;
import sys.dat.MapComparator;
import tpf.dat.cad.CadenceResultSet;
import tpf.dat.cad.CadenceSheaf;

/** does not delete existing files
 * deleting is done outside for instance in {@link CadenceDatabaseHtml} */
class CadenceSheafHtml {
  final File directory;
  final CadenceSheaf cadenceSheaf;
  TriadFormat englishChords = new ChromaticFormat(KeySignature.C, EnglishChords.INSTANCE);
  TriadFormat unicodeChords = new ChromaticFormat(KeySignature.C, new ChromaticUnicode());
  TriadFormat verbatimChords = new VerbatimFormat(KeySignature.C);

  /** @param directory existing, empty directory to write the html files in
   * @param cadenceSheaf
   * @throws IOException */
  CadenceSheafHtml(File directory, CadenceSheaf cadenceSheaf) throws IOException {
    this.directory = directory;
    this.cadenceSheaf = cadenceSheaf;
    // ---
    File indexFile = new File(directory, "index.html");
    HtmlUtf8.index(indexFile.toPath(), getClass().getSimpleName(), "cols=\"200,*\"", "menu.html", "menu", firstFilename(), "main");
    try (HtmlUtf8 menuUtf8 = HtmlUtf8.page(new File(directory, "menu.html").toPath())) {
      menuUtf8.append("<h2>" + cadenceSheaf.sheafFormat().keyMode + "</h2>\n");
      // ---
      {
        File myFile = transitionPage();
        menuUtf8.append("<a href='" + myFile.getName() + "' target='main'>transitions</a><br/>\n");
      }
      // ---
      {
        File cadII = cadencePage("major", "I", "I");
        File cadiI = cadencePage("minmaj", "i", "I");
        File cadIi = cadencePage("majmin", "I", "i");
        File cadii = cadencePage("minor", "i", "i");
        menuUtf8.append("<a href='" + cadII.getName() + "' target='main'>I to I</a><br/>\n");
        menuUtf8.append("<a href='" + cadiI.getName() + "' target='main'>i to I</a><br/>\n");
        menuUtf8.append("<a href='" + cadIi.getName() + "' target='main'>I to i</a><br/>\n");
        menuUtf8.append("<a href='" + cadii.getName() + "' target='main'>i to i</a><br/>\n");
      }
      // ---
      menuUtf8.append("<table>");
      menuUtf8.append("<tr><th colspan=2>total\n");
      for (Triad triad : cadenceSheaf.labelList()) {
        menuUtf8.append("<tr>");
        menuUtf8.append("<td>" + unicodeChords.format(triad));
        menuUtf8.append("<td>" + hyperlink(triad));
        menuUtf8.append("<td>" + cadenceSheaf.myTotal().get(triad));
        menuUtf8.append("</tr>\n");
      }
      menuUtf8.append("</table>");
    }
    exportChordHtml();
  }

  String firstFilename() {
    return toFilename(cadenceSheaf.labelList().get(0));
  }

  private File cadencePage(String myName, String _beg, String _end) throws IOException {
    Triad myBeg = cadenceSheaf.sheafFormat().getTriad(_beg);
    Triad myEnd = cadenceSheaf.sheafFormat().getTriad(_end);
    File file = new File(directory, "cadence_" + myName + ".html");
    try (HtmlUtf8 menuUtf8 = HtmlUtf8.page(file.toPath())) {
      menuUtf8.append("<table border=2>");
      CadenceResultSet myCadenceCollection = cadenceSheaf.fromTo(myBeg, myEnd, CadenceSheaf.maxlength);
      for (List<Triad> myList : myCadenceCollection.getLists()) {
        menuUtf8.append("<tr><td>");
        myList.forEach(triad -> menuUtf8.append(hyperlink(triad) + "&nbsp;&nbsp;"));
        menuUtf8.append("<td>" + myCadenceCollection.get(myList) + "\n");
        menuUtf8.append("</tr>");
      }
      menuUtf8.append("</table>");
    }
    return file;
  }

  private File transitionPage() throws IOException {
    File myFile = new File(directory, "transitions.html");
    try (HtmlUtf8 myMenuUtf8 = HtmlUtf8.page(myFile.toPath())) {
      myMenuUtf8.append("<table border=0>");
      TriadFormat myTriadFormat = new ChromaticFormat(KeySignature.C, new ChromaticUnicode());
      List<TriadTransition> myList = new ArrayList<>(cadenceSheaf.transitionMap().keySet());
      Collections.sort(myList, MapComparator.integerReverse(cadenceSheaf.transitionMap()));
      for (TriadTransition myTriadTransition : myList) {
        myMenuUtf8.append("<tr>");
        myMenuUtf8.append("<td>" + myTriadTransition.toString() + "\n");
        myMenuUtf8.append("<td>" + myTriadTransition.toString(myTriadFormat) + "\n");
        myMenuUtf8.append("<td>" + cadenceSheaf.transitionMap().get(myTriadTransition) + "\n");
        myMenuUtf8.append("</tr>");
      }
      myMenuUtf8.append("</table>");
    }
    return myFile;
  }

  private void exportChordHtml() throws IOException {
    for (Triad myCenter : cadenceSheaf.labelList()) {
      try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(directory, toFilename(myCenter)).toPath())) {
        htmlUtf8.append("<table border=2>");
        htmlUtf8.append("<tr>");
        {
          htmlUtf8.append("<td>");
          List<Triad> myList = new ArrayList<>(cadenceSheaf.bivariateMap().keySet());
          Collections.sort(myList, MapComparator.integerReverse(cadenceSheaf.bivariateMap().getColumnMap(myCenter, myList)));
          htmlUtf8.append("<table border=0>");
          htmlUtf8.append("<tr><th colspan=3>preceeded by:\n");
          for (Triad myPrev : myList) {
            int myInt = cadenceSheaf.bivariateMap().get(myPrev, myCenter);
            if (0 < myInt) {
              htmlUtf8.append("<tr>");
              htmlUtf8.append("<td>" + unicodeChords.format(myPrev));
              htmlUtf8.append("<td>" + hyperlink(myPrev));
              htmlUtf8.append("<td>" + myInt);
              htmlUtf8.append("<tr>\n");
            }
          }
          htmlUtf8.append("</table>");
        }
        {
          htmlUtf8.append("<td>");
          htmlUtf8.append("<h3>&nbsp;" + myCenter + "&nbsp;</h3>\n");
          htmlUtf8.append("<h3>&nbsp;" + englishChords.format(myCenter) + "&nbsp;</h3>\n");
          htmlUtf8.append("<h3>&nbsp;" + verbatimChords.format(myCenter) + "&nbsp;</h3>\n");
        }
        {
          htmlUtf8.append("<td>");
          List<Triad> myList = new ArrayList<>(cadenceSheaf.bivariateMap().keySet());
          Collections.sort(myList, MapComparator.integerReverse(cadenceSheaf.bivariateMap().getRowMap(myCenter, myList)));
          htmlUtf8.append("<table border=0>");
          htmlUtf8.append("<tr><th colspan=3>followed by:");
          for (Triad myNext : myList) {
            int myInt = cadenceSheaf.bivariateMap().get(myCenter, myNext);
            if (0 < myInt) {
              htmlUtf8.append("<tr>");
              htmlUtf8.append("<td>" + unicodeChords.format(myNext));
              htmlUtf8.append("<td>" + hyperlink(myNext));
              htmlUtf8.append("<td>" + myInt);
              htmlUtf8.append("<tr>\n");
            }
          }
          htmlUtf8.append("</table>");
        }
        htmlUtf8.append("</table>");
      }
    }
  }

  private String hyperlink(Triad myTriad) {
    return "<a href='" + toFilename(myTriad) + "' target='main' title='" + englishChords.format(myTriad) + " = " + verbatimChords.format(myTriad) + "'>"
        + cadenceSheaf.sheafFormat().format(myTriad) + "</a>";
  }

  private static String toFilename(Triad myTriad) {
    return myTriad.toString() + ".html";
  }
}
