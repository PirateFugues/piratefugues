// code by jph
package tpf.syn.var;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.sonata.HeptatonicScale;
import ch.alpine.sonata.Torrent;

public class DiatonicVariations {
  final HeptatonicScale diatonicScale;
  final List<AbstractVariation> abstractVariations;

  public DiatonicVariations(HeptatonicScale diatonicScale, Set<Variation> variationSet) {
    this.diatonicScale = diatonicScale;
    // ---
    abstractVariations = variationSet.stream() //
        .map(myVariation -> myVariation.getAbstractVariation(diatonicScale)).collect(Collectors.toList());
  }

  public Stream<Torrent> fromSafe(Torrent torrent) {
    return from(diatonicScale.projectTorrent(torrent));
  }

  public Stream<Torrent> from(Torrent torrent) {
    Stream<Torrent> stream = Stream.of(torrent);
    for (AbstractVariation abstractVariation : abstractVariations)
      stream = stream.flatMap(abstractVariation::vary);
    return stream.map(Torrent::standardForm).distinct();
  }
}
