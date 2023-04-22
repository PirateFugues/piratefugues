package snd.smp;

import junit.framework.TestCase;
import tpf.eng.Division;

public class MetronomeTest extends TestCase {
  public void testSimple() throws InterruptedException {
    Division division = new Division(8, 4, 2, 1);
    try (Metronome metronome = new Metronome()) {
      for (int index = 0; index < 10; ++index) {
        metronome.playDivision(division.depthAt(index));
        Thread.sleep(200);
      }
      Thread.sleep(100);
      for (int index = 0; index < 10; ++index) {
        metronome.playDivision(2);
        Thread.sleep(40);
      }
    }
  }
}
