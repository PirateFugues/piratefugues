// code by jph
package tpf.eng.mod;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;

import ch.alpine.bridge.lang.SI;
import eng.DodecatonicScale;
import eng.Dynamics;
import eng.Note;
import eng.Ornament;
import eng.PitchRange;
import eng.Relation;
import eng.ScaleTranspose;
import eng.Stem;
import eng.Tone;
import eng.Torrent;
import eng.Voice;
import eng.mid.MidiLive;
import mid.Midi;
import tpf.eng.mus.ScoreArrays;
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
  KeyboardSubscriber keyboardSubscriber = new KeyboardSubscriber() {
    Integer myPitch = null;
    long playLive_index = 0;

    @Override
    public void pitchPressed(List<Relation> list) {
      int pitch = list.get(0).integer0;
      if (myPitch == null && scoreModel.canEditTorrents() && isSelectedVoice()) {
        myPitch = pitch;
        playLive_index = System.nanoTime();
        final long playLive_final = playLive_index;
        new Thread(new Runnable() {
          int ticks = cursor_ticks;

          @Override
          public void run() {
            while (playLive_final == playLive_index) {
              int division = scoreModel.myScore.division.depthAt(ticks);
              // System.out.println("called in thread");
              scoreModel.metronome.playDivision(division);
              ++ticks;
              // compensates for lag
              // () * 60000 / (myScoreModel.myScore.bpm * myScoreModel.myScore.quarter)
              long delay_total = SI.MILLISECONDS.longValue(scoreModel.myScore.seconds(ticks - cursor_ticks));
              long sleep = delay_total - (System.nanoTime() - playLive_final) / 1000000; // nano seconds to ms
              if (0 < sleep) // might be negative if there is lag
                try {
                  Thread.sleep(sleep);
                } catch (Exception exception) {
                  exception.printStackTrace();
                }
            }
          }
        }).start();
        // Playback myPlayback = myScoreModel.myVoiceFlavor.getPlayback(0, getIndex());
        MidiLive.play(Relation.live(pitch), scoreModel.transpose, scoreModel.audioModel.getNormalVelocity(), voice.channel);
      }
    }

    @Override
    public void pitchLifted(int pitch, int duration_ms) {
      if (myPitch != null && myPitch == pitch) {
        playLive_index = 0;
        myPitch = null;
        // Playback myPlayback = myScoreModel.myVoiceFlavor.getPlayback(0, getIndex());
        MidiLive.play(Relation.kill(pitch), scoreModel.transpose, Midi.NOTEOFF_VELOCITY_DEFAULT, voice.channel);
        int ticks = (int) Math.ceil(Math.max(1, duration_ms) / SI.MILLISECONDS.doubleValue(scoreModel.myScore.seconds(1)));
        Note myNote = new Note(scoreModel.myScore.keySignature.chromaticScale().getTone(pitch), ticks);
        installNote(cursor_ticks, myNote);
        // previously null, null. true
        scoreModel.fireChange(cursor_ticks, cursor_ticks + myNote.getTicks()); // previously used to pass mouse_ticks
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
   * @param myNote */
  public boolean installNote(int ticks, Note myNote) {
    if (voice.getNote(ticks, false) == null) {
      Torrent myTorrent = new Torrent();
      myTorrent.list.add(myNote);
      Integer myInteger = voice.navigableMap.higherKey(ticks);
      if (myInteger != null)
        myNote.setTicks(Math.min(myNote.getTicks(), myInteger - ticks));
      voice.navigableMap.put(ticks, myTorrent);
      cursor_ticks = ticks + myNote.getTicks();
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
      Note myNote = myEntry.getValue().list.get(index);
      // ---
      if (0 < index) {
        Torrent myTorrent = new Torrent(myEntry.getValue().attributes);
        for (Note myPeek : myEntry.getValue().list.subList(0, index))
          myTorrent.list.add(myPeek.copy());
        voice.navigableMap.put(offset, myTorrent);
        offset += myTorrent.ticks();
      }
      // ---
      Torrent myTorrent = myEntry.getValue();
      myTorrent.list = myTorrent.list.subList(index + 1, myTorrent.list.size());
      if (0 < myTorrent.list.size())
        voice.navigableMap.put(offset + myNote.getTicks(), myTorrent);
      // ---
      scoreModel.fireChange(offset, offset + myNote.getTicks());
    }
  }

  public void increment(int ticks, Note myNote, int delta, boolean isShift) {
    if (canTranspose(myNote, delta)) {
      boolean myBoolean = true;
      if (isShift)
        myBoolean = incrementAccidental(myNote, delta);
      else {
        DodecatonicScale myChromaticScale = scoreModel.myScore.keySignature.chromaticScale();
        increment(myChromaticScale, myNote, delta);
      }
      // ---
      if (myBoolean) {
        scoreModel.playbackModel.restoreSilence();
        // ---
        final int playLive_final = scoreModel.playbackModel.playLive( //
            myNote.tone().pitch(), scoreModel.audioModel.getNormalVelocity(), voice.channel);
        new Thread(new Runnable() {
          @Override
          public void run() {
            try {
              long myLong = SI.MILLISECONDS.longValue(scoreModel.myScore.seconds(myNote.getTicks()));
              Thread.sleep(Math.min(myLong, 800));
            } catch (Exception exception) {
              exception.printStackTrace();
            }
            if (playLive_final == scoreModel.playbackModel.playLive_index)
              scoreModel.playbackModel.restoreSilence();
          }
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

  private static boolean incrementAccidental(Note myNote, int delta) {
    Tone myTone = myNote.tone();
    myNote.setTone(Tone.from(myTone.ivory().ivory(), Math.min(Math.max(-2, myTone.diatoneAlter().alter().delta() + delta), 2)));
    return !myNote.tone().equals(myTone);
  }

  private boolean canTranspose(Note myNote, int delta) {
    return canTranspose(Arrays.asList(myNote), delta);
  }

  public boolean canTranspose(Collection<Note> myCollection, int pitch_delta) {
    boolean myBoolean = true;
    final PitchRange myPitchRange = scoreModel.clefBoundsModel.getPitchRange(voice.clef);
    for (Note myNote : myCollection)
      myBoolean &= myPitchRange.isInside(myNote.tone().pitch() + pitch_delta);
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
    Torrent myTorrent = voice.navigableMap.get(ticks);
    if (myTorrent != null) {
      voice.navigableMap.remove(ticks);
      int end = ticks + myTorrent.ticks();
      voice.shake.subMap(ticks, end).clear();
      voice.press.subMap(ticks, end).clear();
      voice.lyric.subMap(ticks, end).clear();
      voice.fbass.subMap(ticks, end).clear();
      voice.motif.subMap(ticks, end).clear();
      scoreModel.fireChange(ticks, end);
    }
    return myTorrent;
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
    NavigableSet<Integer> myNavigableSet = ScoreArrays.getAlts(Arrays.asList(voice));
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
  public void installOrnament(int ticks, Ornament myOrnament) {
    scoreModel.ornament_selected = myOrnament;
    installOrnament(ticks);
  }

  public void installOrnament(int ticks) {
    voice.shake.put(ticks, scoreModel.ornament_selected);
    scoreModel.requestTickedRepaint();
  }

  public void rotateOrnament(int ticks, int delta) {
    Ornament myOrnament = voice.shake.get(ticks);
    if (myOrnament != null) {
      scoreModel.ornament_selected = myOrnament.loop(delta);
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
  public Dynamics getDynamicsSelected() {
    return scoreModel.dynamics_selected;
  }

  public void installDynamics(int ticks, Dynamics myDynamics) {
    scoreModel.dynamics_selected = myDynamics;
    installDynamics(ticks);
  }

  public void installDynamics(int ticks) {
    voice.press.put(ticks, scoreModel.dynamics_selected);
    scoreModel.requestTickedRepaint();
  }

  public void rotateDynamics(int ticks, int delta) {
    Dynamics myDynamics = voice.press.get(ticks);
    if (myDynamics != null) {
      scoreModel.dynamics_selected = myDynamics.loop(delta);
      voice.press.put(ticks, scoreModel.dynamics_selected);
      scoreModel.requestTickedRepaint();
    }
  }

  public void removeDynamics(int ticks) {
    Dynamics myDynamics = voice.press.remove(ticks);
    if (myDynamics != null)
      scoreModel.requestTickedRepaint();
  }
}
