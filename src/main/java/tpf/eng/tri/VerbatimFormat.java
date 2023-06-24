// code by jph
package tpf.eng.tri;

import java.util.Collection;
import java.util.stream.Collectors;

import eng.KeySignature;
import eng.Natur;
import eng.Triad;
import eng.TriadFormat;

public class VerbatimFormat extends TriadFormat {
  public VerbatimFormat(KeySignature keySignature) {
    for (Triad triad : Triad.values())
      put(triad, getString(keySignature, triad.list));
  }

  public static String getString(KeySignature keySignature, Collection<Natur> collection) {
    return collection.stream() //
        .map(myNatur -> keySignature.chromaticScale().map().get(myNatur).toIvoryAccidentalString()) //
        .collect(Collectors.toList()) //
        .toString().replace(" ", "");
  }
}
