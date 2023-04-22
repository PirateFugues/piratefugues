// code by jph
package tpf.eng.sca;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Stream;

import tpf.eng.Ivory;
import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.Tone;
import tpf.syn.Torrent;

/** methods are final to prevent confusion
 * 
 * immutable */
public class Scale {
  public final Map<Natur, Tone> map;
  public final Set<Natur> set; // = EnumSet // has to be ordered
  private final List<Natur> list;

  public Scale(Map<Natur, Tone> map) {
    this.map = Collections.unmodifiableMap(new EnumMap<>(map));
    set = Collections.unmodifiableSet(EnumSet.copyOf(map.keySet()));
    list = Collections.unmodifiableList(new ArrayList<>(set)); // ordered, since (enum-)set is ordered
  }

  // throws an exception if pitch is not in scale
  public final Ivory getIvoryOfPitch(int pitch) {
    Natur natur = Natur.fromPitch(pitch);
    return map.get(natur).ivory().add((pitch - natur.ordinal()) / 12 * 7);
  }

  public final Tone getTone(int pitch) { // throws an exception if pitch is not in scale
    Ivory ivory = getIvoryOfPitch(pitch);
    return Tone.from(ivory.ivory(), pitch - ivory.white());
  }

  public final Note getNote(int pitch, int ticks) { // throws an exception if pitch is not in scale
    return new Note(getTone(pitch), ticks);
  }

  public final int getPeriod() {
    return map.size();
  }

  /** @param pitch
   * @return true if scale contains pitch */
  private final boolean containsPitch(int pitch) {
    return set.contains(Natur.fromPitch(pitch));
  }

  /** g$ != f
   * 
   * @param tone
   * @return true if myNote.pitch and myNote.ivory match that of some note in scale */
  public final boolean containsTone(Tone tone) {
    boolean status = containsPitch(tone.pitch);
    if (status) {
      Tone ref = getTone(tone.pitch);
      status &= ref.ivory().equals(tone.ivory());
    }
    return status;
  }

  public final int countNonMembers(Stream<Tone> stream) {
    return (int) stream.filter(t -> !containsTone(t)).count();
  }

  public final boolean containsAll(Stream<Tone> stream) {
    return 0 == countNonMembers(stream);
  }

  public final int indexOf(int pitch) throws RuntimeException {
    Natur natur = Natur.fromPitch(pitch);
    int index = list.indexOf(natur);
    if (index < 0)
      throw new RuntimeException("pitch " + pitch + " is not in scale " + set);
    return (pitch - natur.ordinal()) / 12 * getPeriod() + index;
  }

  public final Tone getToneFromIndex(int index) {
    int modus = Math.floorMod(index, getPeriod());
    return map.get(list.get(modus)).transposeByOctaves((index - modus) / getPeriod());
  }

  public final void transposeInstance(Torrent torrent, int delta) {
    torrent.list.forEach(note -> transposeInstance(note, delta));
  }

  public final Torrent transpose(Torrent torrent, int delta) { // only called once outside from here
    Torrent myReturn = new Torrent(torrent.attributes);
    for (Note note : torrent)
      myReturn.list.add(transpose(note, delta));
    return myReturn;
  }

  /** use of function is discouraged
   * 
   * @param note
   * @param delta */
  public final void transposeInstance(Note note, int delta) {
    note.setTone(getToneFromIndex(indexOf(note.getTone().pitch) + delta));
  }

  public final Note transpose(Note note, int delta) {
    return new Note(getToneFromIndex(indexOf(note.getTone().pitch) + delta), note.getTicks());
  }

  public final Torrent inversion(Torrent torrent, int delta) {
    Torrent myReturn = new Torrent(torrent.attributes);
    for (Note note : torrent)
      myReturn.list.add(new Note(getToneFromIndex(delta - indexOf(note.getTone().pitch)), note.getTicks()));
    return myReturn;
  }

  public final void printToneTable() {
    for (Entry<Natur, Tone> entry : map.entrySet())
      System.out.println(entry.getKey() + "\t" + entry.getValue());
  }

  @Override
  public final int hashCode() {
    return map.hashCode();
  }

  @Override
  public final boolean equals(Object object) {
    Scale scale = (Scale) object;
    return map.equals(scale.map);
  }
}
