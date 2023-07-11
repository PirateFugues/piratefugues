package tpf.pag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensors;

class PagesParamTest {
  @Test
  void test() {
    PagesParam pagesParam = new PagesParam();
    pagesParam.measures = Tensors.vector(0, 10, 30);
    assertEquals(pagesParam.pageOf(RealScalar.of(-1)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(0)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(3)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(10)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(12.3)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(30.3)), 2);
    assertEquals(pagesParam.pageOf(RealScalar.of(12330.3)), 2);
  }
}
