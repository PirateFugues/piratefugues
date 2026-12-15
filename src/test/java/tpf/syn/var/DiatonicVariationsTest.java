// code by jph
package tpf.syn.var;

import java.util.EnumSet;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.enc.NativeNoteFormat;

class DiatonicVariationsTest {
  @Test
  void testSimple() {
    System.out.println(KeySignature.Cb.diatonicScale());
    Torrent myT1 = new Torrent();
    myT1.list.add(NativeNoteFormat.INSTANCE.parseNote("c&1 4"));
    myT1.list.add(NativeNoteFormat.INSTANCE.parseNote("c&1 1"));
    // myT1.myList.add(Note.create("g1 2"));
    // myT1.myList.add(Note.create("c2 2"));
    // myT1.myList.add(Note.create("g1 1"));
    // myT1.myList.add(Note.create("c#1 1"));
    // myT1.myList.add(Note.create("b0 1"));
    DiatonicVariations diatonicVars = new DiatonicVariations(KeySignature.Cb.diatonicScale(), EnumSet.of( //
        // Variation.SWAP45,
        Variation.TRANSPOSE
    // , Variation.INVERSION
    ));
    diatonicVars.from(myT1).forEach(myTorrent -> System.out.println(myTorrent.list));
    // ---
  }
}
