// code by jph
package tpf.eng.sub;

public interface AudioSubscriber extends Subscriber {
  void playbackStarted(int ticks);

  void playbackAt(int ticks);

  void playbackStopped();

  void selectionChanged();
}
