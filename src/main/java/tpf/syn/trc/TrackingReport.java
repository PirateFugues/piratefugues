// code by jph
package tpf.syn.trc;

import java.io.File;
import java.io.IOException;
import java.util.NavigableMap;

import ch.alpine.bridge.io.HtmlUtf8;
import tpf.cfg.ExportStatic;
import tpf.prj.bas.TrackingBase;

public class TrackingReport {
  final File root = ExportStatic.INSTANCE.massiveDumpOf(getClass());
  final TrackingBase trackingBase;

  public TrackingReport(TrackingBase trackingBase) {
    this.trackingBase = trackingBase;
  }

  public File asHtml() throws IOException {
    final File myIndex = new File(root, "index.html");
    HtmlUtf8.index(myIndex.toPath(), getClass().getSimpleName(), "cols='120,*'", "menu.html", "length", "length5/index.html", "stats");
    // ---
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, "menu.html").toPath())) {
      for (int maxlength : TrackingBase.valid_range) {
        File myDirectory = new File(root, "length" + maxlength);
        myDirectory.mkdir();
        NavigableMap<TrackingCurve, Integer> myBaseMap = trackingBase.getMap(maxlength);
        File page = new TrackingReportLength(myDirectory, myBaseMap, maxlength).asHtml();
        htmlUtf8.append("<a href='" + myDirectory.getName() + "/" + page.getName() + "' target='stats'>" + maxlength + "</a> ");
        htmlUtf8.append("<small>" + myBaseMap.size() + "</small>");
        htmlUtf8.append("<br/>");
      }
    }
    return myIndex;
  }
}
