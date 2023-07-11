// code by jph
package tpf.eng.mod;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiFunction;

import ch.alpine.bridge.lang.EnumValue;
import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.tmp.ResamplingMethod;
import ch.alpine.tensor.tmp.TimeSeries;
import eng.Diatone;
import eng.DiatoneAlter;
import eng.Dynamic;
import eng.HeptatonicScale;
import eng.Joint;
import eng.Link;
import eng.Note;
import eng.Ornament;
import eng.ScoreEntry;
import eng.Torrent;
import eng.Voice;
import eng.jnt.ScoreJoint;
import eng.jnt.ScoreJoint1;
import eng.scr.Score;
import eng.seq.MidiSequence;
import eng.seq.PostponedSequence;
import eng.tri.Triad;
import eng.utl.Timescale;
import mid.Midi;
import mid.put.rmi.RuntimeMidiPut;
import sys.mat.IntRange;
import sys.mat.IntRanges;
import sys.mat.TwoLists;
import tmp.Manager;
import tpf.HcSvntDracones;
import tpf.eng.sub.AudioSubscriber;
import tpf.eng.sub.InlaySubscriber;
import tpf.mid.cho.ChordScore;
import tpf.mid.cho.ChordScoreEmit;
import tpf.prj.TrackingProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.TrackingBaseSummary;
import tpf.syn.Inlay;

// TODO TPF midi playback in hauptwerk is flawed at the beginning if multi voices use same channel but only one voice defines dynamics at the beginning
// TODO TPF note down is silent when organ is selected
// TODO TPF should be independent of score model! see Playalong
public class AudioModel {
  /** private scaling factor to insert ornaments */
  public static final int FACTOR = 12;
  private static final Random RANDOM = new Random();
  // ---
  public static final List<Scalar> fermataFractions = List.of( //
      RealScalar.ONE, //
      RationalScalar.of(3, 4), //
      RationalScalar.of(2, 3), //
      RationalScalar.of(1, 2), //
      RationalScalar.of(1, 3), //
      RationalScalar.of(1, 4));
  // ---
  public final ScoreModel scoreModel;
  public int audio_ticks = 0;
  public int audio_stops = 0;
  // ---
  public boolean playshake = true;
  public boolean accompany = true; // TODO TPF rename accompany_triads?
  public boolean figuredbass = true;
  public int metronome = 0;
  // ---
  /** use getNormalVelocity() for normal velocity */
  public boolean dynamics = true;
  public Dynamic master = Dynamic.MF;
  /** use getChordVelocity() for chord velocity */
  public int chordVelocity; // assigned in constructor; also used for figuredBass
  public int chordMean = 60;
  /** play all chords by default */
  public boolean chordFilter = false;
  /** play notes pitch neutralized */
  public boolean pitchNeutralized = false;
  public int duration = 0;
  public int division = 0;
  public int dynamicsCoverage = 0;
  public int dynamicsLibrary = 0;
  public int together = 0;
  public int dynamicsInterlock = 0;
  public int heptaDisrupt = 0;
  public int sequenceTracking = 0;
  public int random = 0;
  public static final int randomMax = 10;
  public int dynamicsOrder1Div = 0;
  // ---
  public int staccatoDepth = 0;
  public int staccatoLevel = 0;
  public int swingDepth = 0;
  public int swingLevel = 0;
  public int limp = 0;
  // ---
  /** misnomer now */
  public Scalar fermataFraction = RealScalar.ONE;
  public int ritardandoMeasures = 0;
  public int ritardandoReduction = 0;

  public AudioModel(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    // myPlaybackScheduler = new PlaybackScheduler(myScoreModel);
    // ---
    final String head = getClass().getSimpleName() + ".";
    Manager myManager = scoreModel.manager;
    if (myManager.containsKey(head + "audio_ticks")) {
      setSelectionEnd(myManager.getInteger(head + "audio_stops", audio_stops));
      setSelectionStart(myManager.getInteger(head + "audio_ticks", audio_ticks));
    } else
      selectAll();
    // ---
    playshake = myManager.getBoolean(head + "playshake", playshake);
    accompany = myManager.getBoolean(head + "accompany", accompany);
    figuredbass = myManager.getBoolean(head + "figuredbass", figuredbass);
    metronome = myManager.getInteger(head + "metronome", metronome);
    // ---
    dynamics = myManager.getBoolean(head + "dynamics", dynamics);
    master = EnumValue.match(Dynamic.class, myManager.getString(head + "master", master.toString()));
    {
      chordVelocity = -16 * Math.min(Math.max(0, 4 - scoreModel.myScore.voices()), 2);
      chordVelocity = myManager.getInteger(head + "chordVelocity", chordVelocity);
    }
    chordMean = myManager.getInteger(head + "chordMean", chordMean);
    chordFilter = myManager.getBoolean(head + "chordFilter", chordFilter);
    pitchNeutralized = myManager.getBoolean(head + "pitchNeutralized", pitchNeutralized);
    duration = myManager.getInteger(head + "duration", duration);
    division = myManager.getInteger(head + "division", division);
    together = myManager.getInteger(head + "together", together);
    heptaDisrupt = myManager.getInteger(head + "heptaDisrupt", heptaDisrupt);
    sequenceTracking = myManager.getInteger(head + "sequenceTracking", sequenceTracking);
    random = myManager.getInteger(head + "random", random);
    // ---
    staccatoDepth = myManager.getInteger(head + "staccatoDepth", staccatoDepth);
    staccatoLevel = myManager.getInteger(head + "staccatoLevel", staccatoLevel);
    swingDepth = myManager.getInteger(head + "swingDepth", swingDepth);
    swingLevel = myManager.getInteger(head + "swingLevel", swingLevel);
    // ---
    fermataFraction = Scalars.fromString(myManager.getString(head + "fermataFraction", fermataFraction.toString()));
    ritardandoMeasures = myManager.getInteger(head + "ritardandoMeasures", ritardandoMeasures);
    ritardandoReduction = myManager.getInteger(head + "ritardandoReduction", ritardandoReduction);
    // ---
    scoreModel.inlaySubscribers.add(new InlaySubscriber() {
      @Override
      public void inlayInstalled(Inlay myInlay) {
        int beg = myInlay.getOffset();
        int end = beg + myInlay.total_ticks;
        ensureSelected(beg, end);
      }

      @Override
      public void inlayRemoved() {
        // n.a.
      }
    });
  }

  // TODO TPF limp and ritardando don't go together
  public void togglePlay(final AudioConfiguration audioConfiguration) {
    if (RuntimeMidiPut.INSTANCE.getMidiPut().isRunning()) {
      RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
      if (dynamics)
        HcSvntDracones.getVirtualStudio().sendAllNrpnOff();
    } else {
      MidiSequence myMidiSequence = getSequence(audioConfiguration, PostponedSequence::create);
      scoreModel.playbackScheduler.playSequence(myMidiSequence, audioConfiguration, audio_ticks);
    }
  }

  private Score getPlayScore(final AudioConfiguration audioConfiguration, IntRanges<IntRange> fermatas) {
    Score playScore = new Score();
    playScore.takesHeaderFrom(scoreModel.myScore);
    // ---
    for (Voice voice : audioConfiguration.voices)
      playScore.voices.add(voice);
    playScore.triad.putAll(scoreModel.myScore.triad);
    playScore = playScore.cloneScore();
    // shake is omitted because ornaments will be implemented as notes
    playScore.text.putAll(scoreModel.myScore.text);
    // ---
    final int voices = playScore.voices();
    // ---
    // BEGIN: build notelist
    List<NoteList> noteLists = new LinkedList<>();
    for (int voice : IntRange.positive(voices)) {
      NoteList noteList = new NoteList();
      for (Entry<Integer, Note> entry : playScore.voices.get(voice).getNoteMapAbsolute().entrySet()) {
        final int ticks = entry.getKey();
        final Note note = entry.getValue().copy();
        noteList.addEntry(ticks, note, //
            ticks * FACTOR, new Note(note.tone(), note.ticks() * FACTOR));
      }
      noteLists.add(noteList);
    }
    // END: build notelist
    // ---
    // BEGIN: modify velocity
    {
      final ScoreJoint scoreJoint1 = ScoreJoint1.create(playScore.voices, 0, 0); // here voice content is required
      final int maxDepth = playScore.division.maxDepth;
      /** can be null */
      final TrackingProjection trackingProjection = (TrackingProjection) scoreModel.conditionMap.get(Condition.Tracking);
      // final TrackingBase myTrackingBase = Conditioner.getInstance().getTrackingBase();
      for (int voice : IntRange.positive(voices))
        for (NoteEntry noteEntry : noteLists.get(voice)) {
          double vel = master.volume();
          if (dynamics) {
            Entry<Integer, Dynamic> entry = scoreModel.myScore.voices.get(voice).press.lowerEntry(noteEntry.prev_ticks + 1);
            if (Objects.nonNull(entry))
              vel = entry.getValue().volume();
          }
          // ---
          {
            Ornament ornament = scoreModel.myScore.voices.get(voice).shake.get(noteEntry.prev_ticks);
            if (Objects.nonNull(ornament))
              vel += ornament.velocity_delta;
          }
          // ---
          final int log = playScore.division.log(noteEntry.prev_note.ticks()); // 0 1 2 3 ...
          vel += (log - maxDepth * 0.5) * duration * 0.015; //
          // ---
          vel += (maxDepth * 0.5 - playScore.division.depthAt(noteEntry.prev_ticks)) * division * 0.015; //
          // ---
          {
            Torrent torrent = scoreModel.myScore.voices.get(voice).navigableMap.lowerEntry(noteEntry.prev_ticks + 1).getValue();
            if (torrent.attributes.isAppended())
              vel += dynamicsLibrary * 0.03;
          }
          {
            Joint joint = scoreJoint1.navigableMap.get(noteEntry.prev_ticks);
            List<Integer> ante = joint.pitchAnteSorted();
            List<Integer> post = joint.pitchPostUnsortedList();
            List<Integer> postNote = List.of(noteEntry.prev_note.tone().pitch());
            {
              vel += (post.size() - voices * 0.5) * dynamicsCoverage * 0.01;
              // ---
              vel += (joint.getLinkCount(Link.HOLD) - 1) * dynamicsInterlock * 0.02;
            }
            // ---
            {
              boolean isFree = playScore.voices.get(voice).freeAt(noteEntry.prev_ticks - 1) != 0;
              int dist = TwoLists.directionalDistance(postNote, ante);
              vel += Math.min(dist - 3, 12 - 3) * together * 0.006 * (isFree ? 0.75 : 1.0);
            }
          }
          // ---
          {
            // disruptors
            // if (scoreModel.heptaCoverage.disrupt.containsKey(new ScoreEntry(noteEntry.prev_ticks, voice)))
            // vel += heptaDisrupt * 0.02;
          }
          // ---
          if (Objects.nonNull(trackingProjection)) {
            TrackingBaseSummary trackingBaseSummary = Conditioner.getInstance().getSummary().myTrackingBaseSummary;
            Integer myInteger = trackingProjection.navigableMap.get(new ScoreEntry(noteEntry.prev_ticks, voice));
            if (Objects.nonNull(myInteger)) {
              double value = trackingBaseSummary.getOrdinal(myInteger) - TrackingBaseSummary.buckets * 0.5;
              vel += sequenceTracking / (5.0 * TrackingBaseSummary.buckets) * value * 0.2;
            }
          }
          vel += random * RANDOM.nextGaussian() * 0.08 / randomMax; //
          noteEntry.velocity = vel;
        }
    }
    // END: modify velocity
    // ---
    // BEGIN: modify rhythm
    {
      final int mark = Math.max(1, playScore.division.maxDepth - swingDepth);
      final int mod = playScore.division.valueAtSafe(mark); // min length!
      final int range = playScore.division.valueAtSafe(mark - 1); // min length!
      // System.out.println("div : " + myScore.myDivision);
      // System.out.println("mark : " + mark);
      // System.out.println("mod : " + mod);
      // System.out.println("range: " + range);
      SwingHelper swingHelper = new SwingHelper(mod, range);
      for (int voice : IntRange.positive(voices))
        for (NoteEntry noteEntry : noteLists.get(voice)) {
          { // check beginning
            int pos = noteEntry.prev_ticks;
            int beg = Math.floorDiv(pos, range) * range;
            if (swingHelper.allClear(noteLists.get(voice).navigableSet.subSet(beg, beg + range))) {
              int delta = swingHelper.getRyhtmDelta(pos);
              noteEntry.next_ticks += swingLevel * delta;
              noteEntry.next_note.setTicks(noteEntry.next_note.ticks() - swingLevel * delta);
            }
          }
          { // check end
            int pos = noteEntry.prev_ticks + noteEntry.prev_note.ticks();
            int beg = Math.floorDiv(pos, range) * range;
            if (swingHelper.allClear(noteLists.get(voice).navigableSet.subSet(beg, beg + range))) {
              int delta = swingHelper.getRyhtmDelta(pos);
              noteEntry.next_note.setTicks(noteEntry.next_note.ticks() + swingLevel * delta);
            }
          }
        }
    }
    // END: modify rhythm
    // ---
    // BEGIN: stretch temporal resolution
    List<Voice> chordVoice = new LinkedList<>();
    Timescale.stretch(playScore, 2, 3, 2); // assert that as factor
    if (audioConfiguration.accompany || audioConfiguration.figuredbass) {
      Entry<Integer, Triad> myPrev = null;
      for (Entry<Integer, Triad> entry : scoreModel.myScore.triad.entrySet()) {
        if (Objects.nonNull(myPrev) && //
            myPrev.getKey() + 1 == entry.getKey() && //
            myPrev.getValue().equals(entry.getValue())) {
          int offset = myPrev.getKey() * FACTOR;
          for (int ticks : new IntRange(1, FACTOR)) // = 1; ticks < factor; ++ticks)
            playScore.triad.put(offset + ticks, myPrev.getValue());
        }
        myPrev = entry;
      }
      ChordScore chordScore = HcSvntDracones.getVirtualStudio().createChordScore();
      chordScore.setPitchMean(chordMean);
      if (audioConfiguration.accompany) // TODO TPF not final design
        chordVoice.addAll(ChordScoreEmit.accompaniment( //
            playScore, chordScore, chordFilter, getChordVelocity()).voices);
      if (audioConfiguration.figuredbass)
        chordVoice.addAll(ChordScoreEmit.accompanimentFigured( //
            playScore, chordScore, master.velocity).voices); // deliberately as loud as the average
    }
    for (int voice : IntRange.positive(voices))
      playScore.voices.get(voice).navigableMap.clear();
    // END: stretch temporal resolution
    // ---
    // final Map<Integer, Integer> fermatas = new HashMap<>();
    // IntRanges<IntRange> fermatas = new IntRanges<>();
    {
      // BEGIN: install ornaments
      // System.out.println(" ---------------- install ornaments");
      {
        for (int voice : IntRange.positive(voices)) {
          Map<Integer, Torrent> map = playScore.voices.get(voice).navigableMap;
          for (NoteEntry noteEntry : noteLists.get(voice)) {
            final Torrent torrent = new Torrent();
            torrent.attributes.velocity = noteEntry.getMidiVelocity();
            Ornament ornament = scoreModel.myScore.voices.get(voice).shake.get(noteEntry.prev_ticks);
            if (playshake && ornament != null) {
              if (ornament.equals(Ornament.FERMATA))
                fermatas.union(new IntRange(noteEntry.next_ticks, noteEntry.next_ticks + noteEntry.next_note.ticks()));
              final int unit = ornament.getUnit(FACTOR, scoreModel.myScore.quarter, scoreModel.myScore.atom);
              if (canConvert(scoreModel.myScore, noteEntry.next_note.ticks(), ornament))
                try {
                  HeptatonicScale heptatonicScale = scoreModel.myScore.keySignature.diatonicScale();
                  Map<Diatone, DiatoneAlter> diatoneMap = new HashMap<>(heptatonicScale.diatoneMap());
                  Note note = noteEntry.next_note;
                  DiatoneAlter diatoneAlter = note.tone().diatoneAlter();
                  diatoneMap.put(diatoneAlter.diatone(), diatoneAlter);
                  torrent.list.addAll(ornament.convert(noteEntry.next_note, unit, HeptatonicScale.of(diatoneMap)).list);
                } catch (Exception exception) {
                  throw new RuntimeException(exception);
                }
            }
            if (torrent.list.isEmpty())
              torrent.list.add(noteEntry.next_note);
            map.put(noteEntry.next_ticks, torrent);
          }
        }
      }
      // END: install ornaments
      // ---
      // BEGIN: modify staccato
      for (int voice : IntRange.positive(voices)) {
        Map<Integer, Torrent> map = playScore.voices.get(voice).navigableMap;
        for (NoteEntry noteEntry : noteLists.get(voice)) {
          int log = scoreModel.myScore.division.log(noteEntry.prev_note.ticks());
          if (log <= staccatoDepth) {
            Torrent torrent = map.get(noteEntry.next_ticks);
            if (torrent.list.size() == 1) { // equivalent: no ornament installed. staccato leaves ornaments alone
              Note note = torrent.first();
              note.setTicks(note.ticks() - staccatoLevel * (log + 1));
              note.setTicks(Math.max(1, note.ticks()));
            }
          }
        }
      }
      // END: modify staccato
    }
    if (pitchNeutralized) {
      ChordScore chordScore = HcSvntDracones.getVirtualStudio().createChordScore();
      chordScore.setPitchMean(chordMean);
      playScore = ChordScoreEmit.neutralize(playScore, chordScore, null);
    }
    // ---
    playScore.voices.addAll(chordVoice);
    // ---
    // BEGIN: transpose all notes
    // code equivalent to loop below:
    // playScore.voices.stream() //
    // .flatMap(myVoice -> myVoice.navigableMap.values().stream()) //
    // .flatMap(myTorrent -> myTorrent.list.stream()) //
    // .forEach(myNote -> myNote.setTone(KeySignature.C.dodecatonicScale().getTone(myNote.tone().pitch())));
    // for (Voice myVoice : myPlayScore.myVoices)
    // for (Torrent myTorrent : myVoice.myNavigableMap.values())
    // for (Note myNote : myTorrent.myList)
    // myNote.myTone = KeySignature.C.myChromaticScale.getTone(myNote.myTone.pitch +
    // myScoreModel.transpose);
    // END: transpose all notes
    // ---
    return playScore;
  }

  // make design so that only real scores are passed into here
  public MidiSequence getSequence(final AudioConfiguration audioConfiguration, BiFunction<Score, List<Voice>, MidiSequence> biFunction) {
    IntRanges<IntRange> fermatas = new IntRanges<>();
    Score playScore = getPlayScore(audioConfiguration, fermatas);
    final int audio_first = audio_ticks; // identical with audio_ticks when playback starts, but interval is allowed to change during play
    final int newAudioFirst = audio_first * FACTOR;
    final int newAudioStops = audio_stops * FACTOR;
    // ---
    // for (Voice voice : playScore.voices)
    // voice.channel = HcSvntDracones.getVirtualStudio().channel(voice.channel);
    // ---
    MidiSequence midiSequence = biFunction.apply(playScore, playScore.extract(newAudioFirst, newAudioStops).voices);
    // BEGIN: nrpn
    if (dynamics) {
      midiSequence.setNrpnChannel(HcSvntDracones.getVirtualStudio().nrpn_channel);
      for (Voice voice : playScore.voices) {
        NavigableMap<Integer, Note> navigableMap = voice.getNoteMapAbsolute();
        Integer higher = navigableMap.higherKey(newAudioFirst - 1);
        if (higher != null && higher < newAudioStops) {
          if (!voice.press.containsKey((int) higher)) {
            Entry<Integer, Dynamic> myLo = voice.press.lowerEntry(higher + 1);
            voice.press.put(higher, myLo == null ? master : myLo.getValue());
          }
          // for (Entry<Integer, Dynamic> entry : voice.press.subMap(newAudioFirst, newAudioStops).entrySet())
          // midiSequence.setNrpn( //
          // voice.channel, //
          // entry.getKey() - newAudioFirst, //
          // HcSvntDracones.getVirtualStudio().getNrpnFor(voice.channel, entry.getValue()));
        }
      }
    }
    // END: nrpn
    // BEGIN: ritardando
    {
      Scalar bpm = playScore.bpm;
      TimeSeries timeSeries = TimeSeries.empty(ResamplingMethod.LINEAR_INTERPOLATION);
      // LinearInterpolation linearInterpolation = new LinearInterpolation();
      final int modus = playScore.division.valueAtSafe(3);
      if (limp != 0) // || !fermatas.isEmpty()
        for (int ticks = 0; ticks < playScore.ticks(); ticks += modus) {
          int fermata = 0; // fermatas.containsKey(ticks) ? fermatas.get(ticks) : 0;
          timeSeries.insert(RealScalar.of(ticks), //
              bpm.multiply(RealScalar.of(1 - fermata * 0.3 + limp * 0.005 * RANDOM.nextGaussian())));
        }
      {
        int lasth = playScore.lastHit(); // ... instead of last release
        // ---
        timeSeries.insert(RealScalar.ZERO, bpm);
        // linearInterpolation.loAlt = SI.PER_MINUTE.doubleValue(bpm);
        timeSeries.insert(RealScalar.of(lasth - ritardandoMeasures * playScore.division.valueAtSafe(1)), bpm);
        timeSeries.insert(RealScalar.of(lasth), bpm.multiply(RealScalar.of(1 - ritardandoReduction * 0.09)));
        // linearInterpolation.hiAlt = linearInterpolation.get(lasth);
      }
      // FIXME TPF disabled because problems at end of score
      // final NavigableMap<Integer, Scalar> tempoMap = new TreeMap<>();
      // // System.out.println(myPlayScore.myDivision);
      // {
      // int ticks = newAudioFirst;
      // Scalar prev = playScore.bpm;
      // while (ticks < newAudioStops) {
      // Scalar value = (Scalar) timeSeries.evaluate(RealScalar.of(ticks));
      // if (prev != value) {
      // tempoMap.put(ticks - newAudioFirst, value);
      // prev = value;
      // }
      // int delta = modus - (ticks % modus);
      // ticks += delta;
      // }
      // }
      // // if (ritardandoMeasures != 0 || ritardandoReduction != 0 || limp != 0)
      // if (!fermataFraction.equals(RationalScalar.ONE)) {
      // // System.out.println("---");
      // // IntRanges<IntRange> fermatas = new IntRanges<>(); // TODO TPF take from getPlayScore function
      // fermatas.intersect(newAudioFirst, newAudioStops);
      // // fermatas.print();
      // for (IntRange intRange : fermatas) {
      // intRange = intRange.translate(-newAudioFirst);
      // for (int ticks : intRange)
      // tempoMap.remove(ticks);
      // tempoMap.put(intRange.min(), bpm.multiply(fermataFraction));
      // tempoMap.put(intRange.max(), bpm);
      // }
      // // myTempoMap.entrySet().stream().forEach(System.out::println);
      // }
      // midiSequence.setExtraTempo(tempoMap);
      // System.out.println("---");
      // myNavigableMap.entrySet().forEach(System.out::println);
      // System.out.println("MAPSIZE " + myNavigableMap.size());
      // if (myNavigableMap.isEmpty())
      // System.out.println("map is empty");
    }
    // END: ritardando
    return midiSequence;
  }

  public boolean selectAll() {
    Optional<Integer> optional = scoreModel.myScore.entry();
    if (optional.isPresent())
      updateSelection(optional.get(), scoreModel.myScore.ticks());
    return optional.isPresent();
  }

  public void setSelectionStart(int mouse_ticks) {
    updateSelection(mouse_ticks, Math.max(mouse_ticks + 1, audio_stops));
  }

  public void setSelectionEnd(int mouse_ticks) {
    updateSelection(audio_ticks, Math.max(audio_ticks + 1, mouse_ticks));
  }

  public void ensureSelected(int beg, int end) {
    boolean myBoolean = beg < audio_ticks || audio_stops < end;
    if (myBoolean)
      updateSelection(Math.min(audio_ticks, beg), Math.max(audio_stops, end));
  }

  public void updateSelection(int beg, int end) {
    audio_ticks = beg;
    audio_stops = end;
    scoreModel.playbackScheduler.subscriberList.forEach(AudioSubscriber::selectionChanged);
  }

  public int getNormalVelocity() {
    return master.velocity;
  }

  public int getChordVelocity() {
    return Midi.clip7bit(master.velocity + chordVelocity);
  }

  public static long getTicks(long tickPosition) {
    return tickPosition / FACTOR;
  }

  public static boolean canConvertOriginal(Score score, int ticks, Ornament ornament) {
    return canConvert(score, ticks * FACTOR, ornament);
  }

  private static boolean canConvert(Score score, int ticks, Ornament ornament) {
    final int unit = ornament.getUnit(FACTOR, score.quarter, score.atom);
    return ornament.canConvert(ticks, unit);
  }

  public IntRange getSelectedRange() {
    return new IntRange(audio_ticks, audio_stops);
  }

  public AudioConfiguration getAudioConfiguration(List<Voice> voices) {
    return new AudioConfiguration(voices, accompany, figuredbass, metronome);
  }

  public void manifest(Manager manager) {
    final String head = getClass().getSimpleName() + ".";
    manager.setProperty(head + "audio_ticks", audio_ticks);
    manager.setProperty(head + "audio_stops", audio_stops);
    // ---
    manager.setProperty(head + "playshake", "" + playshake);
    manager.setProperty(head + "accompany", "" + accompany);
    manager.setProperty(head + "figuredbass", "" + figuredbass);
    manager.setProperty(head + "metronome", metronome);
    // ---
    manager.setProperty(head + "dynamics", "" + dynamics);
    manager.setProperty(head + "master", "" + master);
    manager.setProperty(head + "chordVelocity", chordVelocity);
    manager.setProperty(head + "chordMean", chordMean);
    manager.setProperty(head + "chordFilter", "" + chordFilter);
    manager.setProperty(head + "pitchNeutralized", "" + pitchNeutralized);
    // ---
    manager.setProperty(head + "duration", duration);
    manager.setProperty(head + "division", division);
    manager.setProperty(head + "together", together);
    manager.setProperty(head + "heptaDisrupt", heptaDisrupt);
    manager.setProperty(head + "sequenceTracking", sequenceTracking);
    manager.setProperty(head + "random", random);
    // ---
    manager.setProperty(head + "staccatoDepth", "" + staccatoDepth);
    manager.setProperty(head + "staccatoLevel", "" + staccatoLevel);
    manager.setProperty(head + "swingDepth", "" + swingDepth);
    manager.setProperty(head + "swingLevel", "" + swingLevel);
    // ---
    manager.setProperty(head + "fermataFraction", "" + fermataFraction);
    manager.setProperty(head + "ritardandoMeasures", "" + ritardandoMeasures);
    manager.setProperty(head + "ritardandoReduction", "" + ritardandoReduction);
    // ---
  }
}
