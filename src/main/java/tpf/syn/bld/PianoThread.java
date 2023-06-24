// code by jph
package tpf.syn.bld;

import ch.alpine.bridge.lang.SI;
import sys.ThreadSleep;
import tpf.eng.mod.ScoreModel;

public abstract class PianoThread {
  private volatile boolean runningFlag = true;

  public PianoThread(final ScoreModel scoreModel) {
    new Thread(new Runnable() {
      @Override
      public void run() {
        while (runningFlag) {
          long myLong = System.nanoTime();
          boolean myBoolean = scoreModel.pianoBuilder.advance();
          runningFlag &= myBoolean; // this line has to be separate
          long period = SI.NANOSECONDS.longValue(scoreModel.myScore.seconds(1));
          long duration = System.nanoTime() - myLong;
          ThreadSleep.nanos(period - duration);
        }
        stoppedEvent();
      }
    }).start();
  }

  public final void stop() {
    runningFlag = false;
  }

  public abstract void stoppedEvent();
}
