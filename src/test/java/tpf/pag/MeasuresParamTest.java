package tpf.pag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensors;
import snf.MeasuresParam;

class MeasuresParamTest {
  @Test
  void test1() {
    MeasuresParam pagesParam = new MeasuresParam();
    pagesParam.measures = Tensors.vector(0, 10, 30);
    pagesParam.readAhead = RationalScalar.of(1, 4);
    assertEquals(pagesParam.pageOf(RealScalar.of(-1)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(0)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(3)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(9)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(9.7)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(9.8)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(10)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(12.3)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(30.3)), 2);
    assertEquals(pagesParam.pageOf(RealScalar.of(12330.3)), 2);
  }

  @Test
  void test2() {
    MeasuresParam pagesParam = new MeasuresParam();
    pagesParam.measures = Tensors.vector(0, 10, 30);
    pagesParam.readAhead = RationalScalar.of(1, 2);
    assertEquals(pagesParam.pageOf(RealScalar.of(-1)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(0)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(3)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(9)), 0);
    assertEquals(pagesParam.pageOf(RealScalar.of(9.55)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(9.7)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(9.8)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(10)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(12.3)), 1);
    assertEquals(pagesParam.pageOf(RealScalar.of(30.3)), 2);
    assertEquals(pagesParam.pageOf(RealScalar.of(12330.3)), 2);
  }
}
