// code by jph
package usr.dat.sum;

import java.util.Arrays;

import javax.swing.ImageIcon;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.tensor.img.Hue;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagDatabase;
import tpf.dat.TagDatabases;
import tpf.dat.sum.Overview;
import tpf.dat.sum.OverviewHtml;
import tpf.gui.ComponentFactory;
import tpf.gui.dat.MusedataProgressBar;

public class TagDatabaseOverview extends OverviewHtml {
  int fails;
  int total;

  @Override
  protected void enter_protected(Musedata musedata) {
    appendln("<table>"); // border=1
    appendln("<tr>"); // border=1
    appendln("<td>format");
    appendln("<td>tag");
    for (TagDatabase tagDatabase : TagDatabases.all()) {
      String myString = tagDatabase.getClass().getSimpleName();
      appendln("<td>" + myString.substring(0, myString.length() - 8));
    }
    fails = 0;
  }

  @Override
  public void visit(Tag tag) {
    appendln("<tr>");
    appendln("<td width='100px;'>" + tag.getEncoding());
    appendln("<td width='150px;'><b>" + tag.title + "</b>");
    for (TagDatabase tagDatabase : TagDatabases.all()) {
      String string = "";
      boolean flag = false;
      double sat = 0.33;
      if (tagDatabase.hasRequest(tag))
        if (tagDatabase.containsKey(tag))
          string = tagDatabase.getString(tag, "NOSHOW");
        else {
          flag = true;
          string = "?";
          ++fails;
        }
      else
        sat = 0;
      append("<td bgcolor='" + HtmlUtf8.color(Hue.of(flag ? 0. : 1 / 3., sat, 1, 1)) + "' width='100px;'>" + string);
    }
    appendln("</tr>");
  }

  @Override
  protected void leave_protected(Musedata musedata) {
    if (0 < fails)
      append(" <small><b>(" + fails + ")</b></small>");
    total += fails;
  }

  @Override
  protected void close_protected() {
    appendln("<hr/>");
    if (0 < total)
      appendln("undefined <small>" + total + "</small>");
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.brw.png");
  }

  @Override
  public String getToolTipText() {
    return "tabulates content of tag databases";
  }

  public static void listAll() {
    Overview myOverview = new TagDatabaseOverview();
    myOverview.setOpenWhenDone();
    MusedataIterator.over(Musedatas.allValues(), //
        Arrays.asList(myOverview, new MusedataProgressBar()));
  }

  public static void main(String[] args) {
    // quickTest(new TagDatabaseOverview());
    listAll();
  }
}
