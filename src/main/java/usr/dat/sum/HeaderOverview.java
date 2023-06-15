// code by jph
package usr.dat.sum;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import javax.swing.ImageIcon;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Round;
import eng.Division;
import sys.gui.ComponentFactory;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.Voice;
import tpf.prj.BooleanProjection;
import tpf.prj.CrossingProjection;
import tpf.prj.ProjectionAttributes;
import tpf.prj.ScoreImages;
import tpf.utl.Analysis;
import tpf.utl.Distribution;
import tpf.utl.Duplicates;

public class HeaderOverview extends OverviewHtml {
  @Override
  public void enter_protected(Musedata myMusedata) {
    append("<table border=1>\n");
    append(rowHeader());
  }

  @Override
  public void visit(Tag myTag) {
    try {
      Score myScore = ScoreIO.read(myTag);
      String myString = rowOf(myTag, myScore);
      append(myString);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  private static String rowHeader() {
    StringBuilder myStringBuffer = new StringBuilder();
    myStringBuffer.append("<tr>");
    myStringBuffer.append("<th>tag");
    myStringBuffer.append("<th>title/comment/mode/process");
    myStringBuffer.append("<th>tonic/<br/>mode");
    myStringBuffer.append("<th>measure<br/>division");
    myStringBuffer.append("<th>voices: notes [ambitus]");
    // myStringBuffer.append("<th>fbass");
    myStringBuffer.append("<th>duplicate");
    myStringBuffer.append("<th>chord<br/>text<br/>xing");
    myStringBuffer.append("</tr>\n");
    return myStringBuffer.toString();
  }

  private static String rowOf(Tag myTag, Score myScore) {
    StringBuilder myStringBuffer = new StringBuilder();
    myStringBuffer.append("<tr>\n");
    myStringBuffer.append("<td>\n");
    // FIXME TPF acronym is deprecated
    myStringBuffer.append("<acronym title='" + myTag.musedata + "'><b>" + myTag.title + "</b></acronym><br/>\n");
    myStringBuffer.append("<small>" + myTag.getEncoding().toString() + "</small>\n");
    myStringBuffer.append("<td>\n");
    myStringBuffer.append(myScore.title);
    if (!myScore.comment.isEmpty())
      myStringBuffer.append("<br/><i>" + myScore.comment + "</i>\n");
    if (0 < myScore.process.length())
      myStringBuffer.append("<br/>" + myScore.process.toString() + "\n");
    myStringBuffer.append("<td>" + myScore.keySignature.toStringUnicode() + "\n");
    if (myScore.isKeyModeValid)
      myStringBuffer.append("<br/>" + myScore.keyMode + "\n");
    else
      myStringBuffer.append("<br/>?\n");
    Set<Integer> myFactor = new HashSet<>(myScore.division.getFactorList());
    myStringBuffer.append(myFactor.size() == 1 ? "<td>" : "<td bgcolor='#ffe0a6'>");
    myStringBuffer.append("#m=<b>" + myScore.measures() + "</b><br/>\n");
    myStringBuffer.append(myScore.measure() + "=" + Division.toPlainString(myScore.division.getFactorList()) + "<br/>\n");
    // myStringBuffer.append(Division.toPlainString(myScore.myDivision.getList()) );
    myStringBuffer.append("\u2669=" + myScore.quarter + " " + myScore.getMeter().toString() + "\n");
    // List<Note> myList = myScore.allNotes().collect(Collectors.toList());
    // Ratio myRatio = new Ratio(myList.stream().mapToInt(n -> n.myTone.pitch).summaryStatistics());
    // for (Note myNote : myList) {
    // myRatio.num += myNote.myTone.pitch;
    // myRatio.den += myNote.ticks;
    // }
    myStringBuffer.append("<td>\n");
    // myStringBuffer.append(String.format("%.1f", myRatio.toDouble()) + "<br/>\n");
    myStringBuffer.append("<table border=0>\n");
    Iterator<String> myIterator = means(myScore).iterator();
    for (Voice myVoice : myScore.voices) {
      myStringBuffer.append("<tr>");
      myStringBuffer.append("<td>");
      if (0 != myVoice.channel)
        myStringBuffer.append("c<i>" + myVoice.channel + "</i>");
      myStringBuffer.append("<td>n" + myVoice.allNotes().count());
      myStringBuffer.append("<td>");
      Distribution distribution = Analysis.getPitchQ(myVoice);
      Entry<Double, Integer> myLo = distribution.navigableMap.lowerEntry(0.1);
      Entry<Double, Integer> myHi = distribution.navigableMap.lowerEntry(0.9);
      myStringBuffer.append("[" + (myLo == null ? "null" : myLo.getValue()) + " " + (myHi == null ? "null" : myHi.getValue()) + "] \n");
      myStringBuffer.append(myIterator.next());
      myStringBuffer.append("<td>");
      if (0 < myVoice.shake.size())
        myStringBuffer.append("s" + myVoice.shake.size());
      // ---
      myStringBuffer.append("<td>");
      if (0 < myVoice.press.size())
        myStringBuffer.append("d" + myVoice.press.size());
      // ---
      myStringBuffer.append("<td>");
      if (0 < myVoice.lyric.size())
        myStringBuffer.append("l" + myVoice.lyric.size());
      // ---
      myStringBuffer.append("<td>");
      if (0 < myVoice.fbass.size())
        myStringBuffer.append("f" + myVoice.fbass.size());
      // ---
      myStringBuffer.append("<td>");
      if (0 < myVoice.motif.size())
        myStringBuffer.append("m" + myVoice.motif.size());
      myStringBuffer.append("</tr>");
    }
    myStringBuffer.append("</table>\n");
    // ---
    // BEGIN: check for redundancy in voice
    myStringBuffer.append("<td>");
    {
      StringBuilder myDuplicatesTable = new StringBuilder();
      boolean hasDuplicates = false;
      myDuplicatesTable.append("<table border=1>\n");
      double[][] myDouble = Duplicates.redundant(myScore);
      myDuplicatesTable.append("<tr><td>");
      for (int c1 : new IntRange(myDouble.length))
        myDuplicatesTable.append("<th>" + c1);
      for (int c0 : new IntRange(myDouble.length)) {
        myDuplicatesTable.append("<tr>");
        myDuplicatesTable.append("<th>" + c0);
        for (int c1 : new IntRange(myDouble[c0].length)) {
          boolean myBoolean = 0.9 < myDouble[c0][c1];
          hasDuplicates |= myBoolean;
          Scalar rnd = Round._1.apply(RealScalar.of(myDouble[c0][c1] * 100));
          String myString = myBoolean ? rnd.toString() : "";
          myDuplicatesTable.append("<td>" + myString);
        }
        myDuplicatesTable.append("</tr>\n");
      }
      myDuplicatesTable.append("</table>\n");
      if (hasDuplicates)
        myStringBuffer.append(myDuplicatesTable);
      // myComment.append("rep. ");
    }
    // END: check for redundancy in voice
    // ---
    {
      myStringBuffer.append("<td>");
      {
        int myInt = myScore.triad.size();
        myStringBuffer.append((myInt == 0 ? "." : "C" + myInt) + "<br/>\n");
      }
      {
        int myInt = myScore.text.size();
        myStringBuffer.append((myInt == 0 ? "." : "T" + myInt) + "<br/>\n");
      }
      {
        int myInt = 0;
        try {
          BooleanProjection myBooleanProjection = new CrossingProjection();
          myBooleanProjection.setAttributes(new ProjectionAttributes());
          myBooleanProjection.update(new ScoreImages(myScore, ScoreArrays.create(myScore), null));
          myInt = myBooleanProjection.navigableMap.size();
        } catch (Exception myException) {
          myException.printStackTrace();
        }
        myStringBuffer.append((myInt == 0 ? "." : "x" + myInt) + "\n");
      }
    }
    myStringBuffer.append("</tr>\n");
    return myStringBuffer.toString();
  }

  private static List<String> means(Score myScore) {
    return myScore.voices.stream() //
        .map(Voice::pitchNotesRatio) //
        .map(myRatio -> 0 == myRatio.den ? "empty" : String.format("%.1f", myRatio.toDouble())) //
        .collect(Collectors.toList());
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.sty.gif");
  }

  @Override
  public String getToolTipText() {
    return "display of score header info";
  }

  public static void main(String[] args) {
    quickTest(new HeaderOverview());
  }
}
