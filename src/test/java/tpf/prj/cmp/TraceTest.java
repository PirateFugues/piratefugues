// code by jph
package tpf.prj.cmp;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import eng.NativeNoteFormat;

class TraceTest {
  @Test
  void testSimple() {
    Trace trace = new Trace(Stream.of(
        "c0 3", "d0 4", "f0 2", "c1 1").map(NativeNoteFormat.INSTANCE::parseNote).toList());
    System.out.println(trace);
    // Trace myTrace2 = new Trace();
    int myInt = trace.overlap(Stream.of("d0 3","e0 4","g0 2").map(NativeNoteFormat.INSTANCE::parseNote).toList()); // , Note.create("f0 4") , Note.create("d1
                                                                                                                // 4")
    System.out.println(myInt);
  }
}
