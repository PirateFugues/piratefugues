// code by jph
package tpf.syn.var;

import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;

import junit.framework.TestCase;
import tpf.eng.Notes;
import tpf.eng.mus.Score;
import tpf.eng.sca.KeySignature;
import tpf.syn.Torrent;

public class VariationsTest extends TestCase {
  public void testSimple() {
    Score myScore = new Score();
    myScore.quarter = 4;
    Torrent myT1 = new Torrent();
    myT1.list.add(Notes.create("d1 4"));
    myT1.list.add(Notes.create("d1 1"));
    myT1.list.add(Notes.create("g1 2"));
    myT1.list.add(Notes.create("g1 1"));
    myT1.list.add(Notes.create("c1 1"));
    myT1.list.add(Notes.create("b&0 1"));
    Torrent myTC = myT1.cloneTorrent();
    System.out.println(myT1.equals(myTC));
    System.out.println(myT1.hashCode());
    System.out.println(myTC.hashCode());
    Torrent myT2 = new Torrent();
    myT2.list.add(Notes.create("d0 4"));
    myT2.list.add(Notes.create("e0 1"));
    myT2.list.add(Notes.create("f0 2"));
    myT2.list.add(Notes.create("g0 1"));
    myT2.list.add(Notes.create("a0 1"));
    // myAbstractVariation = new InversionVariation(Harmony.SUB1.myScale);
    // myAbstractVariation = ;
    switch (3) {
    case 1:
      Variations variations = new Variations();
      variations.list.add(new ChromaticVariation(KeySignature.C.chromaticScale()));
      // myVariations.myList.add(new HarmonyVariation(myHarmony));
      variations.list.add(new InversionVariation(KeySignature.C.chromaticScale()));
      variations.list.add(new TransposeVariation(KeySignature.C.chromaticScale()));
      // myVariations.myList.add(new AugmentationVariation(new Fraction(2,1)));
      for (Torrent myTorrent : variations.getAll(myT1, new TreeSet<>())) {
        System.out.println(myTorrent.list);
      }
      break;
    case 2:
      Set<Torrent> myS;
      myS = Variations.createTonal(EnumSet.allOf(Variation.class), myT1, new TreeSet<>());
      System.out.println(myS.size());
      // for (Torrent myTorrent : myS)
      // System.out.println(myTorrent.myList);
      // ---
      myS = Variations.createAtonal(KeySignature.C, EnumSet.allOf(Variation.class), myT1, new TreeSet<>());
      System.out.println(myS.size());
      // for (Torrent myTorrent : myS)
      // System.out.println(myTorrent.myList);
      break;
    case 3:
      Set<Torrent> myS1;
      myS1 = Variations.createTonal(EnumSet.of(Variation.TRANSPOSE), myT1, new TreeSet<>());
      System.out.println(myS1.size());
      for (Torrent myTorrent : myS1)
        System.out.println(myTorrent.list);
    }
  }
}
