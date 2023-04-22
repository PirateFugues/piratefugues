// code by jph
package tpf.mid.cho;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import sys.mat.IntRange;
import tpf.eng.Division;
import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.Triad;
import tpf.eng.mus.Attributes;
import tpf.eng.mus.Clef;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.eng.sca.KeySignature;
import tpf.syn.Torrent;

public abstract class ChordScore {
  protected int pitch_mean = 0;
  public final int channel;
  final Score myScore = Score.create(0);
  List<Voice> voicesHi = new ArrayList<>(); // treble
  List<Voice> voicesLo = new ArrayList<>(); // bass clef

  protected ChordScore(int channel) {
    this.channel = channel;
  }

  public void setPitchMean(int mean) {
    pitch_mean = mean;
  }

  public void initFromScore(Score score) {
    setMetric(score.quarter, score.division, score.bpm);
  }

  private void setMetric(int quarter, Division myDivision, float bpm) {
    myScore.quarter = quarter;
    myScore.division = myDivision;
    myScore.bpm = bpm;
  }

  private void setBpm(float bpm) {
    myScore.bpm = bpm;
  }

  /** @param ticks
   * @param mySet
   * @param duration
   * @param velocity is between 0 and 127 */
  public abstract void put(int ticks, int duration, Set<Natur> mySet, int velocity);

  protected void append(List<Torrent> list, int ticks, int duration) {
    int _voice = 0;
    for (Torrent torrent : list) {
      final boolean treble = 0 <= torrent.first().getTone().pitch;
      final List<Voice> voices = treble ? voicesHi : voicesLo;
      boolean myBoolean = false;
      for (; _voice < voices.size(); ++_voice) { // find voice that can insert
        Voice voice = voices.get(_voice);
        int free = voice.freeAt(ticks);
        // System.out.println(voice + " free@" + ticks + " " + free);
        if (duration <= free) {
          voice.navigableMap.put(ticks, torrent);
          myBoolean = true;
          ++_voice;
          break;
        }
      }
      if (!myBoolean) {
        Voice voice = new Voice();
        voice.navigableMap.put(ticks, torrent);
        voice.clef = treble ? Clef.TREBLE : Clef.BASS;
        voice.channel = channel;
        voices.add(voice);
        ++_voice;
      }
    }
  }

  /** @param list
   * @param pitch of note to add
   * @param ticks
   * @param velocity no larger than 127 */
  protected void add(List<Torrent> list, int pitch, int ticks, double velocity) {
    final int vel = (int) Math.round(velocity);
    if (0 < vel) {
      final int rgb = 255 - 2 * vel;
      Note note = myScore.keySignature.chromaticScale().getNote(pitch, ticks);
      Attributes attributes = new Attributes(rgb);
      attributes.velocity = vel;
      Torrent torrent = new Torrent(attributes);
      torrent.list.add(note);
      list.add(torrent);
    }
  }

  public final Score getScore() {
    myScore.voices.clear();
    myScore.voices.addAll(voicesHi);
    myScore.voices.addAll(voicesLo);
    return myScore;
  }

  // ---
  public static Score testScale(ChordScore chordScore, int velocity) {
    chordScore.setBpm(120f);
    List<Natur> list = new LinkedList<>();
    list.addAll(KeySignature.fromType(0).diatonicScale().set);
    list.addAll(KeySignature.fromType(3).diatonicScale().set);
    list.addAll(KeySignature.fromType(-3).diatonicScale().set);
    list.add(list.get(0));
    int ticks = 0;
    for (Natur natur : list) {
      Set<Natur> set = new HashSet<>();
      set.add(natur);
      chordScore.put(ticks, 1, set, velocity);
      ++ticks;
    }
    return chordScore.getScore();
  }

  public static Score testChord(ChordScore chordScore, int velocity) {
    for (int c0 : new IntRange(12 + 1))
      chordScore.put(c0, 1, Triad.major(c0).set, velocity);
    chordScore.setBpm(80f);
    return chordScore.getScore();
  }
}
