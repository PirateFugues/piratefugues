// code by jph
package tpf.eng.mod;

import java.util.Timer;
import java.util.TimerTask;

import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.mid.cmp.AudioConfiguration;
import ch.alpine.sonata.seq.MidiSequence;
import sys.dat.Manager;
import tpf.cfg.TpfLocal;
import tpf.eng.sub.AudioSubscriber;
import tpf.eng.sub.SubscriberList;

public class PlaybackScheduler {
  private final ScoreModel scoreModel;
  public SubscriberList<AudioSubscriber> subscriberList = new SubscriberList<>();
  // ---
  public long millisPlayback = 0;

  public PlaybackScheduler(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    // ---
    subscriberList.add(new AudioSubscriber() {
      long tic;

      @Override
      public void selectionChanged() {
        // n.a.
      }

      @Override
      public void playbackStarted(int ticks) {
        tic = System.nanoTime();
      }

      @Override
      public void playbackStopped() {
        millisPlayback += (System.nanoTime() - tic) / 1E6;
      }

      @Override
      public void playbackAt(int ticks) {
        long now = System.nanoTime();
        millisPlayback += (now - tic) / 1E6;
        tic = now;
      }
    });
    // ---
    Manager manager = scoreModel.manager;
    final String head = getClass().getSimpleName() + ".";
    millisPlayback = manager.getLong(head + "millisPlayback", millisPlayback);
    // ---
  }

  void playSequence(MidiSequence midiSequence, AudioConfiguration audioConfiguration, int audio_first) {
    try {
      TpfLocal.INSTANCE.getMidiPut().startSequence(midiSequence.getSequence());
    } catch (Exception e) {
      e.printStackTrace();
    }
    // ---
    if (TpfLocal.INSTANCE.getMidiPut().isRunning()) {
      subscriberList.forEach(audioSubscriber -> audioSubscriber.playbackStarted(audio_first));
      final Timer timer = new Timer();
      timer.schedule(new TimerTask() {
        int ticks = -1;

        @Override
        public void run() {
          if (TpfLocal.INSTANCE.getMidiPut().isRunning()) {
            // MidiLocal.getInstance().getMidiOutput().getTickPosition() / AudioModel.factor;
            long pos = AdvAudioModel.getTicks(TpfLocal.INSTANCE.getMidiPut().getTickPosition());
            if (ticks != pos) {
              ticks = (int) pos;
              int true_ticks = audio_first + ticks;
              subscriberList.forEach(audioSubscriber -> audioSubscriber.playbackAt(true_ticks));
              // ??? this is wrong if score has changed in the meantime
              ScoreJoint scoreJoint = new ScoreJoint1(scoreModel.snapshot.scoreArray, Math.max(0, true_ticks - 1), true_ticks + 1);
              if (scoreJoint.navigableMap.containsKey(true_ticks)) {
                scoreModel.keyboardModel.setJoint1(scoreJoint.navigableMap.get(true_ticks));
                scoreModel.keyboardModel.fireChange();
              }
            }
          } else {
            subscriberList.forEach(AudioSubscriber::playbackStopped);
            scoreModel.keyboardModel.clearPressedAndJoint();
            scoreModel.keyboardModel.fireChange();
            timer.cancel(); // also cancels TimerTask
          }
        }
      }, 0, 100); // lower bound for redraw
    }
  }

  public void manifest(Manager manager) {
    final String head = getClass().getSimpleName() + ".";
    manager.setProperty(head + "millisPlayback", "" + millisPlayback);
  }
}
