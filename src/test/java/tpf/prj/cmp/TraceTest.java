// code by jph
package tpf.prj.cmp;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import eng.Notes;

class TraceTest {
  @Test
  void testSimple() {
    Trace trace = new Trace(Arrays.asList(Notes.create("c0 3"), Notes.create("d0 4"), Notes.create("f0 2"), Notes.create("c1 1")));
    System.out.println(trace);
    // Trace myTrace2 = new Trace();
    int myInt = trace.overlap(Arrays.asList(Notes.create("d0 3"), Notes.create("e0 4"), Notes.create("g0 2"))); // , Note.create("f0 4") , Note.create("d1
                                                                                                                // 4")
    System.out.println(myInt);
  }
}
