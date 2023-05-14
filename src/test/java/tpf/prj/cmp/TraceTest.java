// code by jph
package tpf.prj.cmp;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import tpf.eng.Notes;

class TraceTest {
  @Test
  void testSimple() {
    Trace myTrace1 = new Trace(Arrays.asList(Notes.create("c0 3"), Notes.create("d0 4"), Notes.create("f0 2"), Notes.create("c1 1")));
    System.out.println(myTrace1);
    // Trace myTrace2 = new Trace();
    int myInt = myTrace1.overlap(Arrays.asList(Notes.create("d0 3"), Notes.create("e0 4"), Notes.create("g0 2"))); // , Note.create("f0 4") , Note.create("d1
                                                                                                                   // 4")
    System.out.println(myInt);
  }
}
