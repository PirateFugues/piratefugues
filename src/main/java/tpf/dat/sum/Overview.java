// code by jph
package tpf.dat.sum;

import java.util.Arrays;

import javax.swing.ImageIcon;
import javax.swing.JMenuItem;

import eng.gui.ComponentFactory;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.can.Canon;
import tpf.gui.dat.MusedataProgressBar;

/** Overview allows to mass analysis of scores in the {@link Musedata} database */
// TODO TPF use autoclosable?
public abstract class Overview extends BaseMusedataVisitor {
  private boolean openWhenDone = false;

  public final void setOpenWhenDone() {
    openWhenDone = true;
  }

  @Override
  public final void afterAll() {
    close();
    if (openWhenDone)
      openAction();
  }

  /** function is called when finished */
  protected void close() {
    // n.a.
  }

  /** implementation opens file in browser, etc. */
  protected void openAction() {
    // n.a.
  }

  /** @return icon to display in {@link JMenuItem}, etc. */
  public ImageIcon getImageIcon() {
    return ComponentFactory.ICON_NULL;
  }

  public String getToolTipText() {
    return null;
  }

  public static void quickTest(Overview overview) {
    overview.setOpenWhenDone();
    MusedataIterator.over(new Canon("OverviewTest").musedataSet, //
        Arrays.asList(overview, new MusedataProgressBar()));
  }
}
