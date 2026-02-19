// code by jph
package tpf.eng.mod;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Repertoire;
import ch.alpine.sonata.scr.TorrentEncoder;
import ch.alpine.sonata.scr.UniformFlatten;
import tpf.syn.var.DiatonicVariations;

class Stencil {
  final int modus;
  final Torrent torrent;
  final String string;

  public Stencil(int modus, Torrent torrent, boolean swap45) {
    this.modus = modus;
    this.torrent = torrent;
    string = TorrentEncoder.encodeIvoryDelta(torrent, swap45, true);
  }
}

public class RepertoireModel {
  final Repertoire repertoire;
  List<Stencil> list = new ArrayList<>();
  final boolean swap45;

  public RepertoireModel(Repertoire repertoire, DiatonicVariations diatonicVariations, boolean swap45) {
    this.repertoire = repertoire;
    this.swap45 = swap45;
    for (Entry<ScoreEntry, Torrent> entry : repertoire.navigableMap.entrySet()) {
      int modus = entry.getKey().ticks() % repertoire.modus_ticks;
      diatonicVariations.fromSafe(entry.getValue()).map(torrent -> new Stencil(modus, torrent, swap45)).forEach(list::add);
    }
    // myList.stream().forEach(s->System.out.println(s.myTorrent.myList));
    // System.out.println(myList.size());
  }

  // splits torrents into smaller torrents if constitute note material
  // TODO TPF this greedy claiming does not work if the first fails, but other stencils would match larger!!!
  public void factor(Voice voice) {
    UniformFlatten.applyTo(voice);
    for (Stencil stencil : list)
      for (int ticks : new LinkedList<>(voice.navigableMap.keySet())) { // preserve old key set because map is altered
        Torrent torrent = voice.navigableMap.get(ticks);
        if (!torrent.attributes.isAppended())
          factor(ticks, torrent, stencil, voice.navigableMap);
      }
  }

  private void factor(int ticks, Torrent torrent, Stencil stencil, NavigableMap<Integer, Torrent> navigableMap) {
    String stringT = TorrentEncoder.encodeIvoryDelta(torrent, swap45, true);
    String stringI = stencil.string; // TorrentEncoder.encode(myPattern);
    Torrent pattern = stencil.torrent;
    int offset = -1;
    do {
      offset = stringT.indexOf(stringI.substring(0, 3), offset + 1);
      // } while (0 <= offset && !myRepertoire.i)sSynced(ticks + myTorrent.ticksBeforeNote(offset), myStencil.modus)); // not efficient
    } while (0 <= offset && !repertoire.isSynced(ticks + torrent.ticksBeforeNote(offset), stencil.modus)); // not efficient
    // condition: material needs to be offset compatible
    if (0 <= offset) { // split existing torrent
      int cutoff = 3; // extend found instance as far as possible
      while (cutoff < pattern.list.size() && stringT.indexOf(stringI.substring(0, cutoff), offset) == offset)
        ++cutoff;
      Torrent iterate;
      if (0 < offset) {
        iterate = Torrent.from(torrent.list.subList(0, offset));
        navigableMap.put(ticks, iterate); // overwrite
      }
      iterate = Torrent.from(torrent.list.subList(offset, offset + cutoff));
      iterate.attributes = pattern.attributes;
      navigableMap.put(ticks + torrent.ticksBeforeNote(offset), iterate);
      if (offset + cutoff < torrent.list.size()) {
        int split = ticks + torrent.ticksBeforeNote(offset + cutoff);
        iterate = Torrent.from(torrent.list.subList(offset + cutoff, torrent.list.size()));
        navigableMap.put(split, iterate); // overwrite
        factor(split, iterate, stencil, navigableMap);
      }
    }
  }
}
