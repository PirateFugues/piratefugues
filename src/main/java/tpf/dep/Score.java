// code by jph
package tpf.dep;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import ch.alpine.bridge.lang.SI;
import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Ceiling;
import eng.Clef;
import eng.Division;
import eng.Hepta;
import eng.KeyMode;
import eng.KeySignature;
import eng.Meter;
import eng.Note;
import eng.ScoreEntry;
import eng.Torrent;
import eng.Triad;
import eng.Voice;
import sys.mat.IntRange;

/** basic information of musical score */
public class Score extends VoiceScore {
  public static final List<Scalar> atoms = Arrays.asList( //
      RealScalar.of(64).reciprocal(), //
      RealScalar.of(48).reciprocal(), //
      RealScalar.of(32).reciprocal(), //
      RealScalar.of(24).reciprocal(), //
      RealScalar.of(16).reciprocal(), //
      RealScalar.of(8).reciprocal());
  public static final Scalar bpm_fallback = SI.PER_MINUTE.quantity(100);
  // --- HEADER
  public String title = "untitled"; // Wohl-Temperirtes Clavier I - Fuga 01
  public String comment = ""; // bwv 847
  public KeySignature keySignature = KeySignature.C;
  private KeyMode keyMode = KeyMode.Ionian;

  public KeyMode keyMode() {
    return keyMode;
  }

  public void setKeyMode(KeyMode keyMode) {
    this.keyMode = Objects.requireNonNull(keyMode);
  }

  public transient boolean isKeyModeValid = true;
  public transient boolean hasDiatonicPrecision = true;
  public int quarter = 2; // ticks per quarter
  public Scalar atom = RationalScalar.of(1, 32);
  public Division division = Division.FALLBACK;
  public int period = 1;
  /** bpm = quarters per minute */
  public Scalar bpm = bpm_fallback;
  // ---
  /** The character | separates multiple voices (Musedata standard), see choral256_01 for instance. */
  /** values are labels from IntrinsicFormat.absolute */
  public NavigableMap<Integer, Triad> triad = new TreeMap<>();
  public NavigableMap<Integer, Hepta> hepta = new TreeMap<>();
  public NavigableMap<Integer, String> text = new TreeMap<>();
  @Deprecated // TODO TPF should be provided through inputreader mechanism
  public transient StringBuilder process = new StringBuilder(); // technical information on how the score was post processed after import

  public static Score create(final int voices) { // use voice=0 for adaptive scores
    Score score = new Score();
    int semi = Ceiling.intValueExact(RationalScalar.of(voices, 2));
    for (int _voice : IntRange.positive(voices)) {
      Voice voice = new Voice();
      if (_voice < semi) {
        voice.clef = Clef.TREBLE;
        // TODO TPF chould use stylist for stem, otherwise redundant
        // myVoice.myStem = voice < new Fraction(semi, 2).ceil() ? Stem.UP : Stem.DN;
      } else {
        voice.clef = Clef.BASS;
        // myVoice.myStem = voice - semi < new Fraction(voices - semi, 2).ceil() ? Stem.UP : Stem.DN;
      }
      score.voices.add(voice);
    }
    return score;
  }

  public void setMetric(Score score) {
    quarter = score.quarter;
    division = score.division;
    bpm = score.bpm;
  }

  public int measure() {
    return division.measure;
  }

  public int measures() {
    return Ceiling.intValueExact(RationalScalar.of(ticks(), measure()));
  }

  public Integer anyEntry(Integer myInteger) {
    myInteger = entry().orElse(myInteger);
    if (!triad.isEmpty())
      myInteger = myInteger == null ? triad.firstKey() : Math.min(triad.firstKey(), myInteger);
    if (!text.isEmpty())
      myInteger = myInteger == null ? text.firstKey() : Math.min(text.firstKey(), myInteger);
    return myInteger;
  }

  public Scalar seconds() {
    return seconds(ticks() - entry().orElse(0));
  }

  /** @param ticks
   * @return duration of ticks in seconds (depends on bpm and quarter) */
  public Scalar seconds(int ticks) {
    return SI.SECONDS.convert(bpm.reciprocal().multiply(RationalScalar.of(ticks, quarter)));
  }

  public Meter getMeter() {
    return Meter.of(quarter, division);
  }

  public Repertoire getRepertoire() {
    Repertoire repertoire = new Repertoire(division.valueAtSafe(period));
    SortedSet<ScoreEntry> set = new TreeSet<>();
    List<NavigableMap<Integer, Note>> noteMaps = new ArrayList<>();
    { // implementation prioritizes by scoreEntry
      int _voice = 0;
      for (Voice voice : voices) {
        noteMaps.add(voice.getNoteMapAbsolute());
        for (int ticks : voice.motif.keySet())
          set.add(new ScoreEntry(ticks, _voice));
        ++_voice;
      }
    }
    for (ScoreEntry scoreEntry : set) {
      int ticks = scoreEntry.ticks();
      int voice = scoreEntry.voice();
      Voice myVoice = voices.get(voice);
      Torrent torrent = new Torrent();
      // System.out.println(""+myVoice.motif);
      int numel = myVoice.motif.get(ticks);
      for (@SuppressWarnings("unused")
      int __ : IntRange.positive(numel)) {
        Note note = noteMaps.get(voice).get(ticks);
        if (note == null)
          break;
        torrent.list.add(note.clone());
        ticks += note.getTicks();
      }
      if (Voice.MOTIF_LENGTH_MIN <= torrent.list.size())
        repertoire.append(scoreEntry, torrent);
    }
    return repertoire;
  }

  /** @param beg
   * @param end */
  public void shiftMaps(int beg, int end) {
    for (Voice voice : voices) {
      shiftMap(voice.shake, beg, end);
      shiftMap(voice.press, beg, end);
      shiftMap(voice.lyric, beg, end);
      shiftMap(voice.fbass, beg, end);
      shiftMap(voice.motif, beg, end);
    }
    shiftMap(triad, beg, end);
    shiftMap(hepta, beg, end);
    shiftMap(text, beg, end);
  }

  /** @param score is trash afterwards */
  public void appendScore(Score score) {
    final int ticks = ticks();
    score.shiftMaps(0, ticks);
    for (int voice : IntRange.positive(voices())) {
      Voice voice0 = voices.get(voice);
      Voice voice1 = score.voices.get(voice);
      shiftMap(voice1.navigableMap, 0, ticks);
      voice0.navigableMap.putAll(voice1.navigableMap);
      voice0.shake.putAll(voice1.shake);
      voice0.press.putAll(voice1.press);
      voice0.lyric.putAll(voice1.lyric);
      voice0.fbass.putAll(voice1.fbass);
      voice0.motif.putAll(voice1.motif);
    }
    triad.putAll(score.triad);
    hepta.putAll(score.hepta);
    text.putAll(score.text);
  }

  /** removes all entries with key greater-equals beg;
   * then reenters ...
   * 
   * @param sortedMap
   * @param beg
   * @param end */
  private static <Type> void shiftMap(SortedMap<Integer, Type> sortedMap, int beg, int end) {
    int delta = end - beg;
    Map<Integer, Type> map = new HashMap<>(sortedMap.tailMap(beg));
    map.keySet().forEach(sortedMap::remove);
    map.entrySet().stream() //
        .filter(entry -> beg <= entry.getKey() + delta) //
        .forEach(entry -> sortedMap.put(entry.getKey() + delta, entry.getValue()));
  }

  public static <Type> void shiftScoreMap(SortedMap<ScoreEntry, Type> sortedMap, int beg, int end) {
    int delta = end - beg;
    Map<ScoreEntry, Type> map = new HashMap<>(sortedMap.tailMap(ScoreEntry.ticksMark(beg)));
    map.keySet().forEach(sortedMap::remove);
    map.entrySet().stream() //
        .filter(entry -> beg <= entry.getKey().ticks() + delta) //
        .forEach(entry -> sortedMap.put(entry.getKey().shift(delta), entry.getValue()));
  }

  public void appendText(int ticks, String string, boolean newLine) {
    text.put(ticks, (text.containsKey(ticks) ? text.get(ticks) + (newLine ? "|" : " ") : "") + string);
  }

  public boolean hasKeyMode(KeyMode keyMode) {
    return isKeyModeValid //
        && this.keyMode.equals(keyMode);
  }

  public void takesHeaderFrom(Score score) { // use voice=0 for adaptive scores
    title = score.title;
    comment = score.comment;
    keySignature = score.keySignature;
    keyMode = score.keyMode;
    isKeyModeValid = score.isKeyModeValid;
    quarter = score.quarter;
    atom = score.atom;
    division = score.division;
    period = score.period;
    bpm = score.bpm;
  }

  public void plagiarizeFrom(Score score) {
    plagiarizeVoicesFrom(score.voices.iterator());
    // ---
    takesHeaderFrom(score);
    // ---
    triad.clear();
    triad.putAll(score.triad);
    // ---
    hepta.clear();
    hepta.putAll(score.hepta);
    // ---
    text.clear();
    text.putAll(score.text);
  }

  public Score cloneScore() {
    // TODO TPF use DeepClone.of(this);
    Score score = create(voices());
    score.plagiarizeFrom(this);
    return score;
  }
}
