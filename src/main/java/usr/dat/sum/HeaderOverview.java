// code by jph
package usr.dat.sum;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Division;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.CrossingProjection;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Duplicates;
import ch.alpine.sonata.utl.ScoreOps;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.InverseCDF;
import ch.alpine.tensor.pdf.d.CategoricalDistribution;
import ch.alpine.tensor.sca.Round;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.OverviewHtml;
import tpf.gui.ComponentFactory;

public class HeaderOverview extends OverviewHtml {
  @Override
  public void enter_protected(Musedata myMusedata) {
    append("<table border=1>\n");
    append(rowHeader());
  }

  @Override
  public void visit(Tag tag) {
    try {
      Score myScore = TagIO.read(tag);
      String myString = rowOf(tag, myScore);
      append(myString);
    } catch (Exception exception) {
      exception.printStackTrace();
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

  private static String rowOf(Tag tag, Score score) {
    StringBuilder myStringBuffer = new StringBuilder();
    myStringBuffer.append("<tr>\n");
    myStringBuffer.append("<td>\n");
    // FIXME TPF acronym is deprecated
    myStringBuffer.append("<acronym title='" + tag.musedata + "'><b>" + tag.title + "</b></acronym><br/>\n");
    myStringBuffer.append("<small>" + tag.getEncoding().toString() + "</small>\n");
    myStringBuffer.append("<td>\n");
    myStringBuffer.append(score.title);
    if (!score.comment.isEmpty())
      myStringBuffer.append("<br/><i>" + score.comment + "</i>\n");
    if (0 < score.process.length())
      myStringBuffer.append("<br/>" + score.process.toString() + "\n");
    myStringBuffer.append("<td>" + score.keySignature.toStringUnicode() + "\n");
    if (score.isKeyModeValid)
      myStringBuffer.append("<br/>" + score.keyMode() + "\n");
    else
      myStringBuffer.append("<br/>?\n");
    Set<Integer> myFactor = new HashSet<>(score.division.getFactorList());
    myStringBuffer.append(myFactor.size() == 1 ? "<td>" : "<td bgcolor='#ffe0a6'>");
    myStringBuffer.append("#m=<b>" + score.measures() + "</b><br/>\n");
    myStringBuffer.append(score.measure() + "=" + Division.toPlainString(score.division.getFactorList()) + "<br/>\n");
    // myStringBuffer.append(Division.toPlainString(myScore.myDivision.getList()) );
    myStringBuffer.append("\u2669=" + score.quarter + " " + score.getMeter().toString() + "\n");
    // List<Note> myList = myScore.allNotes().collect(Collectors.toList());
    // Ratio myRatio = new Ratio(myList.stream().mapToInt(n -> n.myTone.pitch).summaryStatistics());
    // for (Note myNote : myList) {
    // myRatio.num += myNote.myTone.pitch;
    // myRatio.den += myNote.ticks;
    // }
    myStringBuffer.append("<td>\n");
    // myStringBuffer.append(String.format("%.1f", myRatio.toDouble()) + "<br/>\n");
    myStringBuffer.append("<table border=0>\n");
    Iterator<String> myIterator = means(score).iterator();
    for (Voice myVoice : score.voices) {
      myStringBuffer.append("<tr>");
      myStringBuffer.append("<td>");
      // if (0 != myVoice.channel)
      // myStringBuffer.append("c<i>" + myVoice.channel + "</i>");
      myStringBuffer.append("<td>n" + myVoice.allNotes().count());
      myStringBuffer.append("<td>");
      Distribution distribution = getPitchQ(myVoice);
      InverseCDF inverseCDF = InverseCDF.of(distribution);
      Scalar s_lo = inverseCDF.quantile(RealScalar.of(0.1));
      Scalar s_hi = inverseCDF.quantile(RealScalar.of(0.9));
      myStringBuffer.append("[" + s_lo + " " + s_hi + "] \n");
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
      double[][] myDouble = Duplicates.redundant(score);
      myDuplicatesTable.append("<tr><td>");
      for (int c1 : IntRange.positive(myDouble.length))
        myDuplicatesTable.append("<th>" + c1);
      for (int c0 : IntRange.positive(myDouble.length)) {
        myDuplicatesTable.append("<tr>");
        myDuplicatesTable.append("<th>" + c0);
        for (int c1 : IntRange.positive(myDouble[c0].length)) {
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
        int myInt = score.triad.size();
        myStringBuffer.append((myInt == 0 ? "." : "C" + myInt) + "<br/>\n");
      }
      {
        int myInt = score.text.size();
        myStringBuffer.append((myInt == 0 ? "." : "T" + myInt) + "<br/>\n");
      }
      {
        int myInt = 0;
        try {
          BooleanProjection myBooleanProjection = new CrossingProjection();
          myBooleanProjection.setAttributes(new ProjectionAttributes());
          myBooleanProjection.update(new ScoreImages(score, ScoreOps.create(score), null));
          myInt = myBooleanProjection.navigableMap.size();
        } catch (Exception exception) {
          exception.printStackTrace();
        }
        myStringBuffer.append((myInt == 0 ? "." : "x" + myInt) + "\n");
      }
    }
    myStringBuffer.append("</tr>\n");
    return myStringBuffer.toString();
  }

  public static Distribution getPitchQ(Voice voice) {
    Map<Integer, Long> map = voice.allNotes() //
        .collect(Collectors.groupingBy(note -> note.tone().pitch(), Collectors.counting()));
    Tensor unscaledPDF = Tensors.vector(i -> RealScalar.of(map.getOrDefault(i, 0L)), 128);
    return CategoricalDistribution.fromUnscaledPDF(unscaledPDF);
    // return Distribution.createFrom(map);
  }

  private static List<String> means(Score myScore) {
    return myScore.voices.stream() //
        .map(Voice::pitchNotesRatio) //
        .map(myRatio -> 0 == myRatio.den() ? "empty" : String.format("%.1f", myRatio.toDouble())) //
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
