// code by jph
package mid.rmi;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class RemoteMidiOutputServersTest  {
  @Test

  void testSimple() {
    List<String> list = RemoteMidiOutputServers.available(123);
    assertTrue(list.isEmpty());
  }
}
