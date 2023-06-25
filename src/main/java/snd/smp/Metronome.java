// code by jph
package snd.smp;

import java.io.File;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import ch.alpine.tensor.ext.FileNameJoin;

public class Metronome implements AutoCloseable {
  private static final File FILE = FileNameJoin.of("get" , "wav", "metronome");
  /** map is not static for thread safety */
  private final Map<Integer, Collection<Clip>> map = new HashMap<>();

  /** playbacks ticks
   * 
   * @param division determines how loud the tick is played. 0 is loudest. */
  public synchronized void playDivision(int division) {
    if (!map.containsKey(division))
      map.put(division, new LinkedList<>());
    Collection<Clip> collection = map.get(division);
    for (Clip clip : collection)
      if (!clip.isRunning()) {
        clip.setFramePosition(0);
        clip.setMicrosecondPosition(0);
        clip.start();
        return;
      }
    try {
      Clip clip = AudioSystem.getClip();
      clip.open(AudioSystem.getAudioInputStream(new File(FILE, String.format("standard_%02d.wav", division))));
      clip.start();
      collection.add(clip);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** Program seems to also terminate without an explicit call. However, close() is not called automatically. */
  @Override
  public void close() {
    map.values().stream() //
        .flatMap(Collection::stream) //
        .forEach(clip -> {
          clip.stop();
          clip.close();
        });
  }
}
