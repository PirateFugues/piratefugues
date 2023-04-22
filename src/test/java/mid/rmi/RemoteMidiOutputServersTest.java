// code by jph
package mid.rmi;

import java.util.List;

import junit.framework.TestCase;

public class RemoteMidiOutputServersTest extends TestCase {
  public void testSimple() {
    List<String> list = RemoteMidiOutputServers.available(123);
    assertTrue(list.isEmpty());
  }
}
