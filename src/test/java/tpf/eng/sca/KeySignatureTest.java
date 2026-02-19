// code by jph
package tpf.eng.sca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.DiatoneAlter;
import ch.alpine.sonata.HeptatonicScale;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Naturs;
import ch.alpine.sonata.QuintenZirkel;

class KeySignatureTest {
  @Test
  void testPositiveType() {
    assertEquals(KeySignature.fromType(0), KeySignature.C);
    assertEquals(KeySignature.fromType(1), KeySignature.G);
    assertEquals(KeySignature.fromType(2), KeySignature.D);
  }

  @Test
  void testNegativeType() {
    assertEquals(KeySignature.fromType(-1), KeySignature.F);
    assertEquals(KeySignature.fromType(-2), KeySignature.Bb);
  }

  @Test
  void testTonic() {
    assertEquals(Naturs.keySignature(Natur.B), KeySignature.B);
    assertEquals(Naturs.keySignature(Natur.C), KeySignature.C);
    assertEquals(Naturs.keySignature(Natur.CD), KeySignature.Db);
    assertEquals(Naturs.keySignature(Natur.D), KeySignature.D);
  }

  @Test
  void testAll() {
    for (int type = -7; type <= 7; ++type)
      KeySignature.fromType(type);
    assertThrows(Exception.class, () -> KeySignature.fromType(-8));
    assertThrows(Exception.class, () -> KeySignature.fromType(+8));
  }

  @Test
  void testExtreme1() {
    HeptatonicScale dS1 = KeySignature.Cb.diatonicScale();
    HeptatonicScale dS2 = KeySignature.B.diatonicScale();
    assertEquals(dS1.map().keySet(), dS2.map().keySet());
  }

  @Test
  void testExtreme2() {
    HeptatonicScale dS1 = KeySignature.Gb.diatonicScale();
    HeptatonicScale dS2 = KeySignature.Fs.diatonicScale();
    assertEquals(dS1.map().keySet(), dS2.map().keySet());
  }

  @Test
  void testExtreme3() {
    HeptatonicScale dS1 = KeySignature.Db.diatonicScale();
    HeptatonicScale dS2 = KeySignature.Cs.diatonicScale();
    assertEquals(dS1.map().keySet(), dS2.map().keySet());
  }

  @Test
  void testDiatones() {
    Set<DiatoneAlter> set = Stream.of(KeySignature.values()).map(k -> QuintenZirkel.typeToDiatoneAlter(k.type())).collect(Collectors.toSet());
    assertEquals(set.size(), KeySignature.values().length);
  }
}
