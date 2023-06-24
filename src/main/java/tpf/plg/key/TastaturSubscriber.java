// code by jph
package tpf.plg.key;

import javax.swing.JComponent;

public interface TastaturSubscriber {
  public static TastaturSubscriber repaint(JComponent jComponent) {
    return new TastaturSubscriber() {
      @Override
      public void configurationChanged() {
        jComponent.repaint();
      }
    };
  }

  abstract void configurationChanged();
}
