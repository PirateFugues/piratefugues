// code by jph
package usr.dat.sum;

import ch.alpine.sonata.scr.Score;
import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;

abstract class CommonOverviewHtml extends OverviewHtml {
  protected final void appendTagScoreLine(Tag tag, Score myScore) {
    appendln("<h2>" + myScore.title + "</h2>");
    appendln("<table border=1><tr>");
    appendln("<th>" + tag.title);
    appendln("<td>" + myScore.comment);
    appendln("<td>" + myScore.process);
    appendln("<th>" + myScore.keySignature.type() + "=" + myScore.keySignature.toStringUnicode());
    appendln("<th>" + myScore.keyMode());
    appendln("<td>" + "v=" + myScore.voices());
    appendln("</table>&nbsp;");
  }
}
