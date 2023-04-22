// code by jph
package tpf.plg.key;

import javax.swing.JComponent;

import tpf.eng.sub.Subscriber;

public interface TastaturSubscriber extends Subscriber {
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
