// code by jph
package tpf.dat.sum;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Date;
import java.util.Objects;
import java.util.Stack;

import ch.alpine.bridge.io.HtmlUtf8;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Musedata;

/** framework for overview in html format */
public abstract class OverviewHtml extends Overview {
  private File directory;
  private File index;
  private Musedata myFirst = null;
  private Stack<HtmlUtf8> stack = new Stack<>();

  @Override
  public final void beforeAll(int total) {
    directory = ExportStatic.INSTANCE.dumpOf(getClass());
    index = new File(directory, "index.html");
    // ---
    try {
      stack.push(HtmlUtf8.page(new File(directory, "list.html").toPath()));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    appendln("<small>" + new Date() + "</small><br/>");
  }

  /** super class can override function
   * 
   * @return determines whether page starts with default title */
  boolean useDefaultHeader() {
    return true;
  }

  private String myPrefix = "";

  @Override
  public final void beforeEach(Musedata musedata) {
    // write composer name if necessary
    if (myFirst == null)
      myFirst = musedata;
    File file = new File(directory, musedata + ".html");
    if (!myPrefix.equals(musedata.get1stPart())) {
      myPrefix = musedata.get1stPart();
      append("<h3>" + myPrefix + "</h3>\n");
    }
    // ---
    // write musedata name
    append("<a href=\"" + file.getName() + "\" title=\"" + musedata.getDescription("") + "\" target='main'>" + musedata.get2ndPart() + "</a>");
    // ---
    try {
      push(HtmlUtf8.page(file.toPath()));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    if (useDefaultHeader()) {
      appendln("<h1>" + musedata.getDescription(musedata.toString()) + "</h1>");
      Composer composer = TpfLocal.INSTANCE.composers.of(musedata);
      if (Objects.nonNull(composer))
        appendln("<p>by " + composer.getName() + "</p>");
    }
    enter_protected(musedata);
  }

  protected void enter_protected(Musedata musedata) {
    // empty by default
  }

  protected void leave_protected(Musedata musedata) {
    // empty by default
  }

  /** allows to write to menu
   * 
   * @param musedata */
  protected void leave_menu_protected(Musedata musedata) {
    append("<br/>\n");
  }

  @Override
  public final void afterEach(Musedata musedata) {
    leave_protected(musedata);
    pop(); // back to list
    leave_menu_protected(musedata);
  }

  protected void push(HtmlUtf8 htmlUtf8) {
    stack.push(htmlUtf8);
  }

  protected final void append(Object object) {
    stack.peek().append(object);
  }

  protected final void appendln(Object object) {
    append(object);
    append("\n");
  }

  protected void pop() {
    stack.pop().close();
  }

  protected void close_protected() {
    // empty by default
  }

  @Override
  protected final void close() {
    close_protected();
    pop(); // close list
    HtmlUtf8.index(index.toPath(), getClass().getSimpleName(), "cols=\"210,*\"", //
        "list.html", "menu", myFirst + ".html", "main");
    if (myFirst == null)
      try {
        HtmlUtf8.page(new File(directory, "null.html").toPath()).close();
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
  }

  protected File getDirectory() {
    return directory;
  }

  @Override
  public final void openAction() {
    GlobalSwitch.open(index);
  }
}
