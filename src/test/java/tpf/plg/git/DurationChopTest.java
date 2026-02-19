// code by jph
package tpf.plg.git;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class DurationChopTest {
  @Test
  void test() {
    Duration duration = Duration.ofNanos(12_323_423_423L);
    System.out.println(duration);
  }
}
