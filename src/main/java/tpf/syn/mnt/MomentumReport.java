// code by jph
package tpf.syn.mnt;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.stream.Collectors;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.tri.ChromaticFormat;
import ch.alpine.sonata.tri.ChromaticUnicode;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import sys.dat.MapComparator;
import tpf.cfg.ExportStatic;

public class MomentumReport {
  File root = ExportStatic.INSTANCE.dumpOf(getClass());
  final NavigableMap<Momentum, Integer> baseMap;
  TriadFormat triadFormat = new ChromaticFormat(KeySignature.C, new ChromaticUnicode());

  public MomentumReport(NavigableMap<Momentum, Integer> baseMap) {
    this.baseMap = baseMap;
  }

  Map<Momentum, Integer> multiMap = new HashMap<>();

  public File asHtml() throws IOException {
    // NavigableSet<TrackingCurve> myNavigableSet = myBaseMap.keySet().stream() //
    // .map(myTrackingCurve -> myTrackingCurve.subCurve(2)) //
    // .collect(Collectors.toCollection(() -> new TreeSet<>()));
    // ---
    File myIndex = new File(root, "index.html");
    HtmlUtf8.index(myIndex.toPath(), getClass().getSimpleName(), "cols='200,*'", "menu.html", "menu", "main.html", "main");
    List<Momentum> list = Triad.all().stream().map(triad -> new Momentum(List.of(triad))).collect(Collectors.toList());
    {
      Momentum prev = null;
      for (Momentum next : list) {
        if (prev != null)
          private_asHtml(prev, baseMap.subMap(prev, next));
        prev = next;
      }
      private_asHtml(prev, baseMap.tailMap(prev));
      Collections.sort(list, MapComparator.integerReverse(multiMap));
    }
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, "menu.html").toPath())) {
      htmlUtf8.append("<table>\n");
      for (Momentum myMomentum : list) {
        htmlUtf8.append("<tr>");
        htmlUtf8.append("<td>" + multiMap.get(myMomentum));
        htmlUtf8.append("<td><a href='" + myMomentum + ".html" + "' target='main'>" + triadFormat.format(myMomentum.getList().get(0)) + "</a>");
        htmlUtf8.append("</tr>\n");
      }
      htmlUtf8.append("</table>\n");
    }
    // {
    // List<Momentum> myList = new ArrayList<>(myBaseMap.keySet());
    // Collections.sort(myList, MapComparator.integerReverse(myBaseMap));
    // HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(new File(root, "main.html"), false);
    // myMenu.append("<table>\n");
    // myMenu.append("</table>\n");
    // myHtmlUtf8.close();
    // }
    return myIndex;
  }

  private void private_asHtml(Momentum momentum, SortedMap<Momentum, Integer> mySortedMap) throws IOException {
    multiMap.put(momentum, mySortedMap.values().stream().mapToInt(i -> i).sum());
    File file = new File(root, momentum + ".html");
    // ChromaticScale myChromaticScale = KeySignature.C.myChromaticScale;
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(file.toPath())) {
      htmlUtf8.append("<table>\n");
      List<Momentum> myList = new ArrayList<>(mySortedMap.keySet());
      Collections.sort(myList, MapComparator.integerReverse(mySortedMap));
      for (Momentum myEnt : myList) {
        int count = mySortedMap.get(myEnt);
        htmlUtf8.append("<tr>");
        htmlUtf8.append("<td>" + (count == 1 ? "" : "" + count));
        //
        htmlUtf8.append("<td>");
        // if (myList.size() < TrackingBase.max_sequence_length)
        // myHtmlUtf8.append(String.format("<span style='background-color: %s'>", HtmlUtf8.color(Colors.panel)));
        // myHtmlUtf8.append((myBoolean ? "<b>" : "") + myList + (myBoolean ? "</b>" : "") + "<br/>");
        htmlUtf8.append(myEnt.getList().stream().map(triadFormat::format).collect(Collectors.toList()));
        // if (myList.size() < TrackingBase.max_sequence_length)
        // myHtmlUtf8.append("</span>");
        htmlUtf8.append("<td>");
        htmlUtf8.append("<small>" + (myEnt.hashCode() & 0xff) + "</small>");
        htmlUtf8.append("</tr>\n");
      }
      htmlUtf8.append("</table>\n");
    }
  }
}
