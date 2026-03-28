// code by jph
package tpf.syn.trc;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.SortedMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.DodecatonicScale;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Tone;
import ch.alpine.tensor.red.Tally;
import sys.dat.MapComparator;
import tpf.gui.ColorUtil;

class TrackingReportLength {
  final File directory;
  final NavigableMap<TrackingCurve, Integer> baseMap;
  final int maxlength;
  DodecatonicScale chromaticScale = KeySignature.C.dodecatonicScale();

  TrackingReportLength(File directory, NavigableMap<TrackingCurve, Integer> myBaseMap, int maxlength) {
    this.directory = directory;
    this.baseMap = myBaseMap;
    this.maxlength = maxlength;
  }

  File asHtml() throws IOException {
    NavigableSet<TrackingCurve> navigableSet = baseMap.keySet().stream() //
        .map(trackingCurve -> trackingCurve.subCurve(2)) //
        .collect(Collectors.toCollection(() -> new TreeSet<>()));
    Map<TrackingCurve, Integer> map = new HashMap<>();
    {
      TrackingCurve myPrev = null;
      for (TrackingCurve myNext : navigableSet) {
        if (myPrev != null)
          map.put(myPrev, private_asHtml(myPrev, baseMap.subMap(myPrev, myNext)));
        myPrev = myNext;
      }
      map.put(myPrev, private_asHtml(myPrev, baseMap.tailMap(myPrev)));
    }
    // ---
    String myFirst = "";
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(directory, "menu.html").toPath())) {
      htmlUtf8.append("<h3>" + maxlength + "</h3>\n");
      {
        NavigableMap<Integer, Long> navigableMap = //
            Tally.sorted(baseMap.keySet().stream().map(myCurve -> myCurve.toTones(chromaticScale).size()));
        htmlUtf8.append("<p>" + navigableMap + "</p>\n");
      }
      htmlUtf8.append("<table>\n");
      List<TrackingCurve> list = new ArrayList<>(navigableSet);
      Collections.sort(list, MapComparator.integerReverse(map));
      for (TrackingCurve trackingCurve : list) {
        htmlUtf8.append("<tr>");
        htmlUtf8.append("<td>" + map.get(trackingCurve));
        htmlUtf8.append("<td>");
        String myString = trackingCurve + ".html";
        if (myFirst.isEmpty())
          myFirst = myString;
        htmlUtf8.append("<a href='" + myString + "' target='main'>" + trackingCurve.toTones(chromaticScale) + "</a>");
        htmlUtf8.append("</tr>\n");
      }
      htmlUtf8.append("</table>\n");
    }
    // ---
    final File myIndex = new File(directory, "index.html");
    HtmlUtf8.index(myIndex.toPath(), getClass().getSimpleName(), "cols='250,*'", "menu.html", "menu", myFirst, "main");
    return myIndex;
  }

  private int private_asHtml(TrackingCurve myTrackingCurve, SortedMap<TrackingCurve, Integer> mySortedMap) throws IOException {
    File myFile = new File(directory, myTrackingCurve + ".html");
    {
      List<TrackingCurve> keys = new ArrayList<>(mySortedMap.keySet());
      Collections.sort(keys, MapComparator.integerReverse(mySortedMap));
      try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(myFile.toPath())) {
        htmlUtf8.append("<h3>unique " + mySortedMap.size() + "</h3>\n");
        {
          NavigableMap<Integer, Long> myNavigableMap = //
              Tally.sorted(keys.stream().map(myCurve -> myCurve.toTones(chromaticScale).size()));
          htmlUtf8.append("<p>" + myNavigableMap + "</p>\n");
        }
        htmlUtf8.append("<table>\n");
        for (TrackingCurve myCurve : keys) {
          // Entry<TrackingCurve, Integer> myEntry : mySortedMap.entrySet()
          int count = mySortedMap.get(myCurve);
          boolean myBoolean = count != 1;
          htmlUtf8.append("<tr>");
          htmlUtf8.append("<td>" + (count == 1 ? "" : "" + count));
          List<Tone> myList = myCurve.toTones(chromaticScale);
          htmlUtf8.append("<td>");
          if (myList.size() < maxlength)
            htmlUtf8.append(String.format("<span style='background-color: %s'>", HtmlUtf8.color(ColorUtil.GLOBAL.PANEL)));
          htmlUtf8.append((myBoolean ? "<b>" : "") + myList + (myBoolean ? "</b>" : "") + "<br/>");
          if (myList.size() < maxlength)
            htmlUtf8.append("</span>");
          htmlUtf8.append("</tr>\n");
        }
        htmlUtf8.append("</table>\n");
      }
    }
    // ---
    return mySortedMap.values().stream().mapToInt(i -> i).sum();
  }
}
