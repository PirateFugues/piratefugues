// code by jph
package sys.mat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import junit.framework.TestCase;

public class PartitionMapTest extends TestCase {
  public void testSimple() {
    List<Integer> myList = new ArrayList<>();
    Random random = new Random();
    int upper = random.nextInt(10);
    for (int c1 = 0; c1 < upper; ++c1) {
      int num = random.nextInt(1000);
      myList.add(1 + num);
    }
    PartitionMap myPartitionMap = PartitionMap.createFrom(myList, 3);
    System.out.println(myPartitionMap);
    System.out.println(myPartitionMap.getOrdinal(400));
  }
}
