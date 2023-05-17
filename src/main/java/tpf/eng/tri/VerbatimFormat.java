// code by jph
package tpf.eng.tri;

import java.util.Collection;
import java.util.stream.Collectors;

import eng.Natur;
import eng.Triad;
import eng.TriadFormat;
import tpf.eng.sca.KeySignature;

public class VerbatimFormat extends TriadFormat {
  public VerbatimFormat(KeySignature keySignature) {
    for (Triad triad : Triad.values())
      put(triad, getString(keySignature, triad.list));
  }

  public static String getString(KeySignature myKeySignature, Collection<Natur> myCollection) {
    return myCollection.stream() //
        .map(myNatur -> myKeySignature.chromaticScale().map.get(myNatur).toIvoryAccidentalString()) //
        .collect(Collectors.toList()) //
        .toString().replace(" ", "");
  }
}
