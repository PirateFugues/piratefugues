// code by jph
package tpf.mid.cho;

import java.util.Random;

import junit.framework.TestCase;

public class BasisSplineTest extends TestCase {
  public void testSimple() {
    BasisSpline basisSpline = BasisSpline.quadratic;
    System.out.println(basisSpline.support());
    Random random = new Random(System.currentTimeMillis());
    for (int c = 0; c < 10; ++c) {
      double val = random.nextDouble();
      double ext = val * basisSpline.support() - basisSpline.support() / 2.;
      System.out.println(String.format("%8.5f ", ext) + " " + basisSpline.unity(ext));
    }
  }
}
