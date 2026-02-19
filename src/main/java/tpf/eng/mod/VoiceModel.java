// code by jph
package tpf.eng.mod;

import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;

import ch.alpine.bridge.lang.EnumValue;
import ch.alpine.bridge.lang.SI;
import ch.alpine.midkit.Midi;
import ch.alpine.sonata.DodecatonicScale;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScaleTranspose;
import ch.alpine.sonata.Stem;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.jnt.ScoreArrays;
import ch.alpine.sonata.mid.MidiLive;
import ch.alpine.sonata.seq.SimpleChannelMap;
import tpf.cfg.TpfLocal;
import tpf.eng.sub.ClefSubscriber;
import tpf.eng.sub.InlaySubscriber;
import tpf.eng.sub.SubscriberList;
import tpf.plg.key.KeyboardSubscriber;
import tpf.syn.Inlay;

public class VoiceModel {
  public final ScoreModel scoreModel;
  public final Voice voice;
  public Stem stem = Stem.UP; // stem up =1, down =-1
  public int cursor_ticks;
  public final SubscriberList<ClefSubscriber> clefSubscribers = new SubscriberList<>();
  final KeyboardSubscriber keyboardSubscriber = new KeyboardSubscriber() {
    Integer myPitch = null;
    long playLive_index = 0;

    @Override
    public void pitchPressed(List<Relation> list) {
      int pitch = list.get(0).integer0;
      if (myPitch == null && scoreModel.canEditTorrents() && isSelectedVoice()) {
        myPitch = pitch;
        // playLive_index = System.nanoTime();
        // final long playLive_final = playLive_index;
        // new Thread(new Runnable() {
        // int ticks = cursor_ticks;
        //
        // @Override
        // public void run() {
        // while (playLive_final == playLive_index) {
        //// int division = scoreModel.myScore.division.depthAt(ticks);
        // // System.out.println("called in thread");
        //// scoreModel.metronome.playDivision(division);
        // ++ticks;
        // // compensates for lag
        // // () * 60000 / (myScoreModel.myScore.bpm * myScoreModel.myScore.quarter)
        // // TODO TPF use units
        // long delay_total = SI.MILLISECONDS.longValue(scoreModel.myScore.seconds(ticks - cursor_ticks));
        // long sleep = delay_total - (System.nanoTime() - playLive_final) / 1000000; // nano seconds to ms
        // if (0 < sleep) // might be negative if there is lag
        // try {
        // Thread.sleep(sleep);
        // } catch (Exception exception) {
        // exception.printStackTrace();
        // }
        // }
        // }
        // }).start();
        // Playback myPlayback = myScoreModel.myVoiceFlavor.getPlayback(0, getIndex());
        SimpleChannelMap simpleChannelMap = new SimpleChannelMap(scoreModel.myScore.voices);
        new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play(Relation.live(pitch), scoreModel.audioModel.getNormalVelocity(), //
            simpleChannelMap.channel(voice.midiInstrument));
      }
    }

    @Override
    public void pitchLifted(int pitch, int duration_ms) {
      if (myPitch != null && myPitch == pitch) {
        playLive_index = 0;
        myPitch = null;
        SimpleChannelMap simpleChannelMap = new SimpleChannelMap(scoreModel.myScore.voices);
        // Playback myPlayback = myScoreModel.myVoiceFlavor.getPlayback(0, getIndex());
        new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play(Relation.kill(pitch), Midi.NOTEOFF_VELOCITY_DEFAULT, //
            simpleChannelMap.channel(voice.midiInstrument));
        int ticks = (int) Math.ceil(Math.max(1, duration_ms) / SI.MILLISECONDS.doubleValue(scoreModel.myScore.seconds(1)));
        Note note = new Note(scoreModel.myScore.keySignature.dodecatonicScale().getTone(pitch), ticks);
        installNote(cursor_ticks, note);
        // previously null, null. true
        scoreModel.fireChange(cursor_ticks, cursor_ticks + note.ticks()); // previously used to pass mouse_ticks
      }
    }

    @Override
    public void backwards() {
      // n.a.
    }
  };
  // ---
  // public final NavigableMap<Integer, InlayBuffer> myTangensMap = new TreeMap<>(); // ??? build
  public final NavigableMap<Integer, Inlay> inlayMap = new TreeMap<>();
  /** for all notes inclusive [c0 <-> c1] use [0,13) */
  public PitchRange pitchRange;

  public VoiceModel(ScoreModel myScoreModel, Voice myVoice) {
    this.scoreModel = myScoreModel;
    myScoreModel.keyboardModel.keyboardSubscribers.add(keyboardSubscriber);
    this.voice = myVoice;
    cursor_ticks = myVoice.ticks();
    // ---
    final int voice = getIndex();
    if (myScoreModel.manager.containsKey("PitchRange." + voice + ".min"))
      pitchRange = new PitchRange( //
          myScoreModel.manager.getInteger("PitchRange." + voice + ".min", -12), //
          myScoreModel.manager.getInteger("PitchRange." + voice + ".max", +12));
    else
      pitchRange = myVoice.getPitchRange() // if voice contains notes
          .orElse(myScoreModel.clefBoundsModel.getPitchRange(myVoice.clef)); // if voice is empty
  }

  public int getIndex() {
    return scoreModel.myScore.voices.indexOf(voice);
  }

  public boolean isSelectedVoice() {
    return scoreModel.selectedVoiceIndex == getIndex();
  }

  /** installs myNote at ticks, if another note does not already exist at ticks. the duration of the note is truncated if duration would overlap with other
   * notes.
   * 
   * @param ticks
   * @param note */
  public boolean installNote(int ticks, Note note) {
    if (voice.getNote(ticks, false) == null) {
      Torrent torrent = new Torrent();
      torrent.list.add(note);
      Integer myInteger = voice.navigableMap.higherKey(ticks);
      if (myInteger != null)
        note.setTicks(Math.min(note.ticks(), myInteger - ticks));
      voice.navigableMap.put(ticks, torrent);
      cursor_ticks = ticks + note.ticks();
      // fireChange(ticks, ticks + myNote.ticks, false);
      scoreModel.requestTickedRepaint();
      return true;
    }
    return false;
  }

  public void removeNote(int ticks) {
    Entry<Integer, Torrent> myEntry = voice.getEntryOver(ticks);
    if (myEntry != null) {
      int offset = myEntry.getKey();
      voice.navigableMap.remove(offset);
      // ---
      int index = myEntry.getValue().getIndexOfNoteAt(ticks - offset, false); //
      Note note = myEntry.getValue().list.get(index);
      // ---
      if (0 < index) {
        Torrent torrent = new Torrent(myEntry.getValue().attributes);
        for (Note myPeek : myEntry.getValue().list.subList(0, index))
          torrent.list.add(myPeek.copy());
        voice.navigableMap.put(offset, torrent);
        offset += torrent.ticks();
      }
      // ---
      Torrent torrent = myEntry.getValue();
      torrent.list = torrent.list.subList(index + 1, torrent.list.size());
      if (0 < torrent.list.size())
        voice.navigableMap.put(offset + note.ticks(), torrent);
      // ---
      scoreModel.fireChange(offset, offset + note.ticks());
    }
  }

  public void increment(int ticks, Note note, int delta, boolean isShift) {
    if (canTranspose(note, delta)) {
      boolean myBoolean = true;
      if (isShift)
        myBoolean = incrementAccidental(note, delta);
      else {
        DodecatonicScale myChromaticScale = scoreModel.myScore.keySignature.dodecatonicScale();
        increment(myChromaticScale, note, delta);
      }
      // ---
      if (myBoolean) {
        scoreModel.playbackModel.restoreSilence();
        // ---
        final int playLive_final = scoreModel.playbackModel.playLive( //
            note.tone().pitch(), scoreModel.audioModel.getNormalVelocity(), //
            0 // voice.channel // FIXME TPF
        );
        new Thread(() -> {
          try {
            long myLong = SI.MILLISECONDS.longValue(scoreModel.myScore.seconds(note.ticks()));
            Thread.sleep(Math.min(myLong, 800));
          } catch (Exception exception) {
            exception.printStackTrace();
          }
          if (playLive_final == scoreModel.playbackModel.playLive_index)
            scoreModel.playbackModel.restoreSilence();
        }).start();
        fireChangeAround(ticks);
      }
    }
  }

  /** @param myNote used by reference, possibly modified on return
   * @param delta
   * @return */
  private static void increment(DodecatonicScale chromaticScale, Note myNote, int delta) {
    ScaleTranspose scaleTranspose = new ScaleTranspose(chromaticScale);
    myNote.setTone(scaleTranspose.transpose(myNote, delta).tone());
  }

  private static boolean incrementAccidental(Note note, int delta) {
    Tone tone = note.tone();
    note.setTone(Tone.from(tone.ivory(), Math.min(Math.max(-2, tone.diatoneAlter().alter().delta() + delta), 2)));
    return !note.tone().equals(tone);
  }

  private boolean canTranspose(Note myNote, int delta) {
    return canTranspose(List.of(myNote), delta);
  }

  public boolean canTranspose(Collection<Note> collection, int pitch_delta) {
    boolean myBoolean = true;
    final PitchRange myPitchRange = scoreModel.clefBoundsModel.getPitchRange(voice.clef);
    for (Note note : collection)
      myBoolean &= myPitchRange.isInside(note.tone().pitch() + pitch_delta);
    return myBoolean;
  }

  public boolean installTorrent(int ticks, Torrent myTorrent) {
    int length = myTorrent.ticks();
    boolean myBoolean = length <= voice.freeAt(ticks);
    if (myBoolean) {
      voice.navigableMap.put(ticks, myTorrent);
      scoreModel.fireChange(ticks, ticks + length);
    }
    return myBoolean;
  }

  public Torrent removeTorrent(int ticks) {
    Torrent torrent = voice.navigableMap.get(ticks);
    if (torrent != null) {
      voice.navigableMap.remove(ticks);
      int end = ticks + torrent.ticks();
      voice.shake.subMap(ticks, end).clear();
      voice.press.subMap(ticks, end).clear();
      voice.lyric.subMap(ticks, end).clear();
      voice.fbass.subMap(ticks, end).clear();
      voice.motif.subMap(ticks, end).clear();
      scoreModel.fireChange(ticks, end);
    }
    return torrent;
  }

  /** install of myInlay only occurs if there is sufficient space
   * 
   * @param myInlay */
  public void install(Inlay myInlay) {
    Entry<Integer, Inlay> myEntry = inlayMap.lowerEntry(myInlay.getOffset() + myInlay.total_ticks);
    if (myEntry == null ? true : myEntry.getValue().getOffset() + myEntry.getValue().total_ticks <= myInlay.getOffset()) {
      inlayMap.put(myInlay.getOffset(), myInlay); // important to add, so that voice.flatten is blocked
      updateInlay(myInlay);
      scoreModel.inlaySubscribers.forEach( //
          myInlaySubscriber -> myInlaySubscriber.inlayInstalled(myInlay));
    }
  }

  public void updateInlay(Inlay myInlay) {
    final int ticks = myInlay.getOffset();
    voice.navigableMap.put(ticks, myInlay.getSelected());
    // if (myInlay.getSelected().myAttributes.isAppended())
    // myVoice.motif.remove(ticks);
    // else
    // myVoice.motif.put(ticks, myInlay.getSelected().myList.size());
    scoreModel.fireChange(myInlay.getOffset(), myInlay.getOffset() + myInlay.total_ticks);
  }

  public void finalizeInlay(Inlay myInlay) {
    inlayMap.remove(myInlay.getOffset());
    scoreModel.inlaySubscribers.forEach(InlaySubscriber::inlayRemoved);
    scoreModel.fireChange(myInlay.getOffset(), myInlay.getOffset() + myInlay.total_ticks);
  }

  public Inlay getInlayOver(int mouse_ticks) {
    Entry<Integer, Inlay> myEntry = inlayMap.lowerEntry(mouse_ticks + 1);
    if (myEntry != null) {
      Inlay myInlay = myEntry.getValue();
      if (mouse_ticks < myInlay.getOffset() + myInlay.total_ticks)
        return myInlay;
    }
    return null;
  }

  public void deinstall(Inlay myInlay) {
    inlayMap.remove(myInlay.getOffset());
    voice.navigableMap.remove(myInlay.getOffset());
    scoreModel.inlaySubscribers.forEach(InlaySubscriber::inlayRemoved);
    scoreModel.fireChange(myInlay.getOffset(), myInlay.getOffset() + myInlay.total_ticks);
  }

  public void fireChangeAround(int mouse_ticks) {
    NavigableSet<Integer> myNavigableSet = ScoreArrays.getAlts(List.of(voice));
    myNavigableSet.add(scoreModel.myScore.ticks());
    int beg = myNavigableSet.lower(mouse_ticks + 1) == null ? 0 : myNavigableSet.lower(mouse_ticks + 1);
    int end = myNavigableSet.higher(mouse_ticks) == null ? voice.ticks() : myNavigableSet.higher(mouse_ticks);
    // System.out.println("fireChangeAround " + beg + " " + end);
    scoreModel.audioModel.ensureSelected(beg, end);
    scoreModel.fireChange(beg, end);
  }

  // /** beg and end don't have to be exact. they are extended to the first tick positions that have a hit
  // *
  // * @param beg is null, if notes in voice have not changed
  // * @param end
  // * @param isFinal false for drag operations, during which flatten and factor is prohibitive */
  // @Deprecated
  // public void fireChange_DEPR(int beg, int end) {
  // myScoreModel.requestTickedRepaint();
  // }
  //
  void mainfest() {
    final int voice = getIndex();
    scoreModel.manager.setProperty("PitchRange." + voice + ".min", "" + pitchRange.min());
    scoreModel.manager.setProperty("PitchRange." + voice + ".max", "" + pitchRange.max());
  }

  public Ornament getOrnamentSelected() {
    return scoreModel.ornament_selected;
  }

  // ---
  public void installOrnament(int ticks, Ornament ornament) {
    scoreModel.ornament_selected = ornament;
    installOrnament(ticks);
  }

  public void installOrnament(int ticks) {
    voice.shake.put(ticks, scoreModel.ornament_selected);
    scoreModel.requestTickedRepaint();
  }

  public void rotateOrnament(int ticks, int delta) {
    Ornament ornament = voice.shake.get(ticks);
    if (ornament != null) {
      scoreModel.ornament_selected = EnumValue.cycle(ornament, delta);
      voice.shake.put(ticks, scoreModel.ornament_selected);
      scoreModel.requestTickedRepaint();
    }
  }

  public void removeOrnament(int ticks) {
    Ornament myOrnament = voice.shake.remove(ticks);
    if (myOrnament != null)
      scoreModel.requestTickedRepaint();
  }

  // ---
  public Dynamic getDynamicsSelected() {
    return scoreModel.dynamics_selected;
  }

  public void installDynamics(int ticks, Dynamic dynamics) {
    scoreModel.dynamics_selected = dynamics;
    installDynamics(ticks);
  }

  public void installDynamics(int ticks) {
    voice.press.put(ticks, scoreModel.dynamics_selected);
    scoreModel.requestTickedRepaint();
  }

  public void rotateDynamics(int ticks, int delta) {
    Dynamic dynamic = voice.press.get(ticks);
    if (dynamic != null) {
      scoreModel.dynamics_selected = EnumValue.cycle(dynamic, delta);
      voice.press.put(ticks, scoreModel.dynamics_selected);
      scoreModel.requestTickedRepaint();
    }
  }

  public void removeDynamics(int ticks) {
    Dynamic dynamics = voice.press.remove(ticks);
    if (dynamics != null)
      scoreModel.requestTickedRepaint();
  }
}
