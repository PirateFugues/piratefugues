package snd.smp;

import org.junit.jupiter.api.Test;

import tpf.eng.Division;

class MetronomeTest {
  @Test
  void testSimple() throws InterruptedException {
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
