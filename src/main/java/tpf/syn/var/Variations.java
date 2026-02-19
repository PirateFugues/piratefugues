// code by jph
package tpf.syn.var;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Torrent;

public class Variations {
  public List<AbstractVariation> list = new LinkedList<>();

  /** @param template
   * @param set
   * @return set of torrents that each begin with a note between c0 and b0 */
  public final Set<Torrent> getAll(Torrent template, Set<Torrent> set) {
    template = template.cloneTorrent();
    // template.transposeByOctave(-(template.first().tone().ivory().octave() - Tone.CENTER_OCTAVE));
    set.add(template);
    for (AbstractVariation abstractVariation : list)
      for (Torrent clone : new HashSet<>(set)) {
        // abstractVariation.vary(clone).forEach(myTorrent -> {
        // myTorrent.transposeByOctave(-(myTorrent.first().tone().ivory().octave() - Tone.CENTER_OCTAVE));
        // set.add(myTorrent);
        // });
      }
    return set;
  }

  public static Set<Torrent> create(boolean tonal, KeySignature keySignature, Set<Variation> variationSet, Torrent torrent) {
    if (tonal)
      return createTonal(variationSet, torrent, new HashSet<>());
    return createAtonal(keySignature, variationSet, torrent, new HashSet<>());
  }

  public static Set<Torrent> createTonal(Set<Variation> variationSet, Torrent torrent, Set<Torrent> set) {
    // for (KeySignature keySignature : KeySignature.values())
    // // TODO TPF not all KeySignatures are realistic, possibly use from Musedata plugin +-7n
    // if (keySignature.diatonicScale().containsAll(torrent.list.stream().map(myNote -> myNote.tone()))) {
    // Variations variations = new Variations();
    // variations.list.addAll(variationSet.stream() //
    // .map(myVariation -> myVariation.getAbstractVariation(keySignature.diatonicScale())).collect(Collectors.toList()));
    // set.addAll(variations.getAll(torrent, new HashSet<>()));
    // }
    // return set;
    return Set.of();
  }

  public static Set<Torrent> createAtonal(KeySignature keySignature, Set<Variation> variationSet, Torrent torrent, Set<Torrent> set) {
    Variations variations = new Variations();
    variations.list.addAll(variationSet.stream() //
        .map(myVariation -> myVariation.getAbstractVariation(keySignature.dodecatonicScale())).collect(Collectors.toList()));
    set.addAll(variations.getAll(torrent, new HashSet<>()));
    return set;
  }
}
