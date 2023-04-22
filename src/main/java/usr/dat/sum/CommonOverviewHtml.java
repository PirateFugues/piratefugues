// code by jph
package usr.dat.sum;

import tpf.dat.Tag;
import tpf.dat.sum.OverviewHtml;
import tpf.eng.mus.Score;

abstract class CommonOverviewHtml extends OverviewHtml {
  protected final void appendTagScoreLine(Tag myTag, Score myScore) {
    appendln("<h2>" + myScore.title + "</h2>");
    appendln("<table border=1><tr>");
    appendln("<th>" + myTag.title);
    appendln("<td>" + myScore.comment);
    appendln("<td>" + myScore.process);
    appendln("<th>" + myScore.keySignature.type() + "=" + myScore.keySignature.toStringUnicode());
    appendln("<th>" + myScore.keyMode);
    appendln("<td>" + "v=" + myScore.voices());
    appendln("</table>&nbsp;");
  }
}
