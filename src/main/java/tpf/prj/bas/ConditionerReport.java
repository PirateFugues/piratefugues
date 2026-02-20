// code by jph
package tpf.prj.bas;

import java.io.File;
import java.io.IOException;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.Division;
import sys.dat.PartitionMap;
import sys.mat.IntRange;
import tpf.cfg.ExportStatic;
import tpf.dat.Musedata;

public class ConditionerReport {
  final Conditioner myConditioner;

  public ConditionerReport(Conditioner myConditioner) {
    this.myConditioner = myConditioner;
  }

  public File asHtml() throws IOException {
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(ExportStatic.INSTANCE.dumpOf(ConditionerReport.class), "index.html").toPath())) {
      htmlUtf8.append("<h1>Report</h1>\n");
      // ---
      for (Musedata myMusedata : myConditioner.getMusedataSet())
        htmlUtf8.append(myMusedata + "<br/>\n");
      // ---
      htmlUtf8.append("<h2>Absolute numbers</h2>\n");
      htmlUtf8.append("<table border=1>\n");
      // myHtmlUtf8.append("<tr><td>Order0ModBase<td>" + myConditioner.getOrder0ModBase().myBaseJointMap.size() + "</tr>\n");
      htmlUtf8.append("<tr><td>Order0RawBase<td>" + myConditioner.getOrder0RawBase().baseJointMap.size() + "</tr>\n");
      htmlUtf8.append("<tr><td>Order1DivBase<td>");
      // for (int division : new IntRange(DivisionBase.division_threshold)) {
      // reinstate || why is getInstance invoked here !?
      // Map<Joint, Integer> myMap = Conditioner.getInstance().getOrder1DivBase().getJointMapFor(division);
      // myHtmlUtf8.append("div@ " + division + " " + myMap.size() + "<br/>\n");
      // }
      for (int length : TrackingBase.valid_range) {
        htmlUtf8.append("<tr><td>TrackingBase[" + length + "]<td>" + Conditioner.getInstance().getTrackingBase().getMap(length).size() + "</tr>\n");
      }
      htmlUtf8.append("</tr>\n");
      htmlUtf8.append("</table>\n");
      // ---
      htmlUtf8.append("<h2>Conditions that depend on the number of voices:</h2>\n");
      for (int voice = 1; voice < JointBaseSummary.voices_threshold; ++voice) {
        htmlUtf8.append("<h3>Voices: " + voice + "</h3>\n");
        htmlUtf8.append("<table border=1>\n");
        // myHtmlUtf8.append("<tr><td>Order0ModBase<td>" + //
        // myConditioner.getSummary().myOrder0ModBaseSummary.myPartitionMapList.get(voice).toString() + "</tr>\n");
        htmlUtf8.append("<tr><td>Order0RawBase<td>" + //
            myConditioner.getSummary().myOrder0RawBaseSummary.myPartitionMapList.get(voice).toString() + "</tr>\n");
        htmlUtf8.append("<tr><td>Order1DivBase<td>");
        int limit = myConditioner.getSummary().myOrder1DivBaseSummary.getMaxDivision(voice);
        for (int division : IntRange.positive(limit + 1)) {
          PartitionMap myMap = myConditioner.getSummary().myOrder1DivBaseSummary.getPartitionMap(division, voice); // getOrder1DivBase()
          // if (myMap.containsKey(voice))
          htmlUtf8.append("div@ " + division + " " + myMap.toString() + "<br/>\n");
        }
        htmlUtf8.append("</tr>\n");
        htmlUtf8.append("</table>\n");
      }
      // ---
      // myHtmlUtf8.append("<h2>Single voice relations</h2>\n");
      // myHtmlUtf8.append("<table border=1>\n");
      // myHtmlUtf8.append("<tr><td>Voice1Div<td>");
      // for (int division = 0; division < ProjectionBaseDivision.division_threshold; ++division) {
      // Map<Integer, PartitionMap> myMap = myConditioner.getVoice1DivBase().getPartitionMapFor(division);
      // if (myMap.containsKey(1))
      // myHtmlUtf8.append("div@ " + division + " " + myMap.get(1).toString() + "<br/>\n");
      // }
      // myHtmlUtf8.append("</tr>\n");
      // myHtmlUtf8.append("</table>\n");
      // ---
      return htmlUtf8.file();
    }
  }

  /** @param voice between 1, 2, ..., 8
   * @param myDivision
   * @return */
  public String asString(int voice, Division myDivision) {
    StringBuilder myStringBuilder = new StringBuilder();
    if (voice < JointBaseSummary.voices_threshold)
      try {
        // myStringBuilder.append("0mod " + myConditioner.getSummary().myOrder0ModBaseSummary.myPartitionMapList.get(voice).getCollectionSize() + "("
        // + myConditioner.getOrder0ModBase().myBaseJointMap.size() + "); ");
        myStringBuilder.append("0raw " + myConditioner.getSummary().myOrder0RawBaseSummary.myPartitionMapList.get(voice).getCollectionSize() + "("
            + myConditioner.getOrder0RawBase().baseJointMap.size() + "); ");
        // ---
        myStringBuilder.append("track " + myConditioner.getSummary().myTrackingBaseSummary.getStats() + "; ");
        myStringBuilder.append("moment " + myConditioner.getSummary().myMomentumBaseSummary.getStats() + "; ");
        // ---
        myStringBuilder.append("1div");
        for (int division : IntRange.positive(myDivision.maxDepth + 1)) {
          PartitionMap myPartitionMap = myConditioner.getSummary().myOrder1DivBaseSummary.getPartitionMap(division, voice);
          // if (myPartitionMap != null)
          {
            // reinstate
            // Map<Joint, Integer> myMap = myConditioner.getOrder1DivBase().getJointMapFor(division);
            // myStringBuilder.append(" @" + division + " " + myPartitionMap.getCollectionSize() + "(" + myMap.size() + ")");
          }
        }
        // myStringBuilder.append("; ");
        //
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    return myStringBuilder.toString();
  }
}
