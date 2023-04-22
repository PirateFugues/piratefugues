// code by jph
package tpf.eng.sub;

import tpf.prj.bas.Conditioner;

public interface ConditionerSubscriber extends Subscriber {
  /** when entering loading procedure */
  default void onStarted() {
    // empty by default
  }

  /** after loading process is complete
   * 
   * @param myConditioner */
  void onLoaded(Conditioner myConditioner);
  // /** when conditioner is unloaded */
  // default void onUnloaded() {
  // }
}
