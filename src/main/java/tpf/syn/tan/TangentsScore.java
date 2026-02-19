// code by jph
package tpf.syn.tan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import ch.alpine.sonata.Division;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScaleTranspose;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.chq.IntegerQ;

public class TangentsScore {
  /** reference */
  private final Score score;
  public final List<TangentsVoice> tangentsVoices = new ArrayList<>();
  /** Transit are for fast lookup */
  final Map<Tangents, SortedSet<ScoreEntry>> map = new HashMap<>();
  private int _voice = 0;

  public TangentsScore(Score score) {
    this.score = score;
    feedVoices(score.voices);
  }

  public void feedVoices(List<Voice> voices) {
    for (Voice voice : voices) {
      TangentsVoice tangentsVoice = new TangentsVoice(score.division, voice);
      for (Entry<Integer, Tangents> entry : tangentsVoice.navigableMap.entrySet()) {
        int ticks = entry.getKey();
        Tangents tangents = entry.getValue();
        if (!map.containsKey(tangents))
          map.put(tangents, new TreeSet<>());
        ScoreEntry scoreEntry = new ScoreEntry(ticks, _voice);
        map.get(tangents).add(scoreEntry);
      }
      // myVoices.add(myClone);
      tangentsVoices.add(tangentsVoice);
      ++_voice;
    }
  }

  Set<Torrent> solutionSet(Tangents tangents, Division division, Note myPoke, KeySignature keySignature, Integer maxwidth) {
    final Set<Torrent> sortedSet = new HashSet<>(); // use of set prevents duplicates
    if (map.containsKey(tangents)) { // there is hope
      for (ScoreEntry scoreEntry : map.get(tangents)) {
        final int beg = scoreEntry.ticks() + Scalars.intValueExact(tangents.ticks_post.multiply(RealScalar.of(score.division.measure)));
        Entry<Integer, Torrent> entry = tangentsVoices.get(scoreEntry.voice()).voice.getEntryOver(beg);
        if (entry != null) {
          Torrent torrent = entry.getValue().cloneTorrent();
          NavigableMap<Integer, Note> navigableMap = torrent.getNoteMapAbsolute(entry.getKey());
          Note peek = navigableMap.get(scoreEntry.ticks());
          if (maxwidth == null)
            navigableMap = (NavigableMap<Integer, Note>) navigableMap.tailMap(beg);
          else {
            int max = maxwidth * score.measure() / division.measure;
            navigableMap = (NavigableMap<Integer, Note>) navigableMap.subMap(beg, beg + max + 1); // +1 is for gluing
          }
          // ---
          if (!navigableMap.isEmpty()) {
            torrent.list.clear();
            for (Entry<Integer, Note> next : navigableMap.entrySet()) {
              int ticks = next.getKey();
              int modus = score.division.modMeasure(ticks);
              Scalar myModus = Rational.of(modus * division.measure, score.measure());
              if (IntegerQ.of(myModus) && score.division.depthAt(ticks) == division.depthAt(Scalars.intValueExact(myModus))) {
                Note note = next.getValue();
                Scalar myDurat = Rational.of(note.ticks() * division.measure, score.measure());
                if (IntegerQ.of(myDurat)) {
                  note = keySignature.diatonicScale().projectNote(note); // used to be myScore.myKeyS...
                  note.setTicks(Scalars.intValueExact(myDurat));
                  torrent.list.add(note);
                } else
                  break;
              } else
                break;
            }
            if (!torrent.list.isEmpty()) {
              // used to be myScore.myKeyS...
              ScaleTranspose scaleTranspose = new ScaleTranspose(keySignature.diatonicScale());
              scaleTranspose.transposeInstance(torrent, myPoke.tone().ivory().ivory() - peek.tone().ivory().ivory());
              sortedSet.add(torrent);
            }
          }
        }
      }
    }
    return sortedSet;
  }

  public Set<ScoreEntry> getTransitLocations(Tangents tangents) {
    return map.containsKey(tangents) ? map.get(tangents) : new HashSet<>();
  }
}
