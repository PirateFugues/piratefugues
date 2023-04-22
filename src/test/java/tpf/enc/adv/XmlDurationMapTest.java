// code by jph
package tpf.enc.adv;

import java.util.Arrays;
import java.util.Map.Entry;

import junit.framework.TestCase;
import tpf.eng.Division;

public class XmlDurationMapTest extends TestCase {
  public void testSimple() {
    XmlDurationMap xmlDurationMap = new XmlDurationMap(new Division(Arrays.asList(12, 6, 3, 1)), 3, 1);
    xmlDurationMap.printout();
    // ---
    for (Entry<Integer, XmlNote> entry : xmlDurationMap.getPartials().entrySet())
      System.out.println(entry.getKey() + " " + entry.getValue().toLyString());
  }
}
