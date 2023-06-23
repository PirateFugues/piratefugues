// code by jph
package tpf.eng.sca;

import org.junit.jupiter.api.Test;

class ScaleCreatorTest {
  @Test
  void test() {
    System.out.println("blues " + ScaleCreator.getBlues(0).map().values());
    System.out.println("whole " + ScaleCreator.getWholeTone(0).map().values());
    System.out.println("jewish " + ScaleCreator.getJewish(0).map().values());
    System.out.println("DoubleHarmonic " + ScaleCreator.getDoubleHarmonic(0).map().values());
    System.out.println("pentamaj " + ScaleCreator.getPentatonicMajor(0).map().values());
    System.out.println("pentamin " + ScaleCreator.getPentatonicMinor(0).map().values());
    System.out.println("insen " + ScaleCreator.getInsen(0).map().values());
    System.out.println("hirajoshi " + ScaleCreator.getHirajoshi(0).map().values());
  }
}
