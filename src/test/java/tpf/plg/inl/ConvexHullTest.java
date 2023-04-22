// code by jph
package tpf.plg.inl;

import java.awt.geom.Point2D;
import java.util.LinkedList;
import java.util.List;

import junit.framework.TestCase;

public class ConvexHullTest extends TestCase {
  static void demo(List<Point2D> myList) {
    for (Point2D myPoint2D : myList)
      System.out.println(myPoint2D);
    System.out.println("---");
    for (Point2D myPoint2D : ConvexHull.grahamScan(myList))
      System.out.println(myPoint2D);
  }

  // test client
  public void testSimple() {
    List<Point2D> myList = new LinkedList<>();
    myList.add(new Point2D.Double(-1, 2));
    myList.add(new Point2D.Double(1, -1));
    myList.add(new Point2D.Double(3, -1));
    myList.add(new Point2D.Double(1, 1));
    myList.add(new Point2D.Double(2, 2));
    myList.add(new Point2D.Double(2, 2));
    myList.add(new Point2D.Double(2, 2));
    myList.add(new Point2D.Double(0, -1));
    myList.add(new Point2D.Double(0, -1));
    myList.add(new Point2D.Double(2, -1));
    myList.add(new Point2D.Double(2, -1));
    demo(myList);
  }
}
