// code by jph
package tpf.utl.ext;

import sys.ProcessManager;
import tpf.cfg.LocalStatic;

@Deprecated
class HeadlessPianoteq {
  static final HeadlessPianoteq instance = new HeadlessPianoteq();
  Process myProcess = null;

  /** starts Pianoteq only if not already running
   * non-blocking
   * 
   * @return */
  synchronized boolean start() {
    if (myProcess == null) {
      ProcessManager myProcessManager = new ProcessManager(new Pianoteq().headless());
      myProcessManager.setSilent();
      myProcess = myProcessManager.executeSafe(LocalStatic.INSTANCE.getProcessFile(getClass()).toPath());
    }
    return myProcess != null;
  }

  synchronized void stop() {
    if (myProcess != null) {
      myProcess.destroy();
      myProcess = null;
    }
  }

  static boolean state(boolean selected) {
    if (selected)
      return instance.start();
    instance.stop();
    return false;
  }
}
