// code by jph
package tpf.enc.adv;

import java.util.Arrays;
import java.util.Map.Entry;

import org.junit.jupiter.api.Test;

import eng.Division;
import eng.enc.utl.XmlDurationMap;
import eng.xml.XmlNote;

class XmlDurationMapTest {
  @Test
  void testSimple() {
    XmlDurationMap xmlDurationMap = new XmlDurationMap(new Division(Arrays.asList(12, 6, 3, 1)), 3, 1);
    xmlDurationMap.printout();
    // ---
    for (Entry<Integer, XmlNote> entry : xmlDurationMap.getPartials().entrySet())
      System.out.println(entry.getKey() + " " + entry.getValue().toLyString());
  }
}
