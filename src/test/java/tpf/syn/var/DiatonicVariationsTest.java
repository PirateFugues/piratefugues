// code by jph
package tpf.syn.var;

import java.util.EnumSet;

import junit.framework.TestCase;
import tpf.eng.Notes;
import tpf.eng.sca.KeySignature;
import tpf.syn.Torrent;

public class DiatonicVariationsTest extends TestCase {
  public void testSimple() {
    System.out.println(KeySignature.Cb.diatonicScale());
    Torrent myT1 = new Torrent();
    myT1.list.add(Notes.create("c&1 4"));
    myT1.list.add(Notes.create("c&1 1"));
    // myT1.myList.add(Note.create("g1 2"));
    // myT1.myList.add(Note.create("c2 2"));
    // myT1.myList.add(Note.create("g1 1"));
    // myT1.myList.add(Note.create("c#1 1"));
    // myT1.myList.add(Note.create("b0 1"));
    DiatonicVariations myDiatonicVars = new DiatonicVariations(KeySignature.Cb.diatonicScale(), EnumSet.of( //
        Variation.SWAP45, Variation.TRANSPOSE, Variation.INVERSION));
    myDiatonicVars.from(myT1).forEach(myTorrent -> System.out.println(myTorrent.list));
    // ---
  }
}
