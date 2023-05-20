// code by jph
package usr.dat.sum;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.TreeSet;

import javax.swing.ImageIcon;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.tensor.img.Hue;
import sys.gui.ComponentFactory;
import sys.mat.IntRange;
import tpf.dat.Canon;
import tpf.dat.CanonBuilder;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;
import tpf.eng.mus.Score;
import tpf.gui.dat.MusedataProgressBar;

public class BwvIndexOverview extends OverviewHtml {
  public static int bwvMax = 1128;
  // ---
  double sat = 0.33;
  // ---
  NavigableSet<Integer> myReportedSet = new TreeSet<>();
  BwvIndex myBwvIndex = new BwvIndex();

  int getScoreCount(int bwv) {
    return myBwvIndex.myIndexMap.containsKey(bwv) ? myBwvIndex.myIndexMap.get(bwv).size() : 0;
  }

  int sum;

  @Override
  protected void enter_protected(Musedata myMusedata) {
    sum = 0;
    if (myBwvIndex.myMusedataMap.containsKey(myMusedata)) {
      IntRange myIntRange = myBwvIndex.myMusedataMap.get(myMusedata);
      appendln("<table>");
      appendln("<tr><th>BWV<td></tr>");
      for (int bwv : myIntRange) {
        myReportedSet.add(bwv);
        int count = getScoreCount(bwv);
        boolean flag = count == 0;
        sum += flag ? 1 : 0;
        append("<tr>");
        append("<th bgcolor='" + HtmlUtf8.color(Hue.of(flag ? 0.0 : 1 / 3., sat, 1, 1)) + "' width='50px;'>" + bwv);
        append("<td>");
        if (!flag) {
          append("<table>");
          for (Tag myTag : myBwvIndex.myIndexMap.get(bwv)) {
            append("<tr>");
            append("<td>" + myTag.title.substring(7));
            append("<td>" + myTag.getEncoding());
            try {
              Score myScore = ScoreIO.read(myTag);
              append("<td>" + myScore.comment);
              append("<td>" + myScore.title);
            } catch (Exception myException) {
              append("<td>FAIL" + myException.getMessage());
            }
            appendln("</tr>");
          }
          appendln("</table>");
        }
        appendln("</tr>");
      }
      appendln("</table>");
    }
  }

  @Override
  protected void leave_menu_protected(Musedata myMusedata) {
    if (0 < sum)
      append(" <small><b>(" + sum + ")</b></small>");
    appendln("<br/>");
    Entry<Musedata, IntRange> myEntry = myBwvIndex.myMusedataMap.higherEntry(myMusedata);
    if (myEntry != null) {
      IntRange myIntRange = myBwvIndex.myMusedataMap.get(myMusedata);
      if (myIntRange.max != myEntry.getValue().min) {
        appendln(new IntRange(myIntRange.max, myEntry.getValue().min) + "<br/>");
      }
    }
  }

  void unindexed() {
    File myFile = new File(getDirectory(), "unindexed.html");
    push(HtmlUtf8.page(myFile));
    int sum = 0;
    {
      append("<table>\n");
      append("<tr><th>BWV<td></tr>\n");
      for (int bwv : new IntRange(1, bwvMax + 1))
        if (!myReportedSet.contains(bwv)) {
          int count = getScoreCount(bwv);
          boolean flag = count == 0;
          sum += flag ? 1 : 0;
          append("<tr>");
          append("<th bgcolor='" + HtmlUtf8.color(Hue.of(flag ? 0. : 1 / 3., sat, 1, 1)) + "' width='50px;'>" + bwv);
          append("<td>");
          if (!flag)
            myBwvIndex.myIndexMap.get(bwv) //
                .forEach(myTag -> append(myTag.title.substring(7) + " "));
          append("</tr>\n");
        }
      append("</table>");
    }
    pop();
    appendln("<a href='" + myFile.getName() + "' target='main'>Unindexed</a>");
    if (0 < sum)
      appendln(" <small>(" + sum + ")</small>");
  }

  @Override
  protected void close_protected() {
    appendln("<hr/>");
    // ---
    unindexed();
    appendln("<p>" + (bwvMax - myBwvIndex.myIndexMap.size()) + " missing</p>");
    appendln("<p>" + myBwvIndex.myIndexMap.values().stream().flatMap(List::stream).count() + " total scores</p>");
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.jsb.jpg");
  }

  @Override
  public String getToolTipText() {
    return "lists available scores sorted by bwv index, highlights missing";
  }

  public static void main(String[] args) {
    CanonBuilder.manifestAll();
    OverviewHtml myOverviewHtml = new BwvIndexOverview();
    myOverviewHtml.setOpenWhenDone();
    MusedataIterator.inThread(new Canon("ComposerBach").musedataSet, //
        Arrays.asList(myOverviewHtml, new MusedataProgressBar()));
    System.out.println("done");
  }
}
