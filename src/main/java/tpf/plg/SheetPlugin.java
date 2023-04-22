// code by jph
package tpf.plg;

import tpf.eng.sub.AudioSubscriber;

abstract class SheetPlugin extends ScrollablePlugin {
  private SheetPlugin thisPlugin() {
    return this;
  }

  private AudioSubscriber audioSubscriber = new AudioSubscriber() {
    @Override
    public void playbackStarted(int ticks) {
      scoreModel.auto_scroll = true;
    }

    @Override
    public void playbackAt(int ticks) {
      if (scoreModel.auto_scroll)
        if (thisPlugin() == abstractFrame.getAbstractPlugin())
          ensureVisible(ticks);
    }

    @Override
    public void playbackStopped() {
      // n.a.
    }

    @Override
    public void selectionChanged() {
      // n.a.
    }
  };

  protected void registerAudioSubscriber() {
    scoreModel.playbackScheduler.subscriberList.add(audioSubscriber);
  }
}
