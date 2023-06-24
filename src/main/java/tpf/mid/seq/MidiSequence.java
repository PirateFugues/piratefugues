// code by jph
// http://www.recordingblogs.com/sa/tabid/88/Default.aspx?topic=MIDI+meta+messages
// http://www.deluge.co/?q=midi-tempo-bpm
package tpf.mid.seq;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import ch.alpine.bridge.lang.SI;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.exp.Log;
import eng.Meter;
import eng.Torrent;
import eng.Voice;
import mid.Midi;
import sys.mat.IntRange;
import tpf.ThePirateFugues;
import tpf.dep.Score;
import tpf.eng.mus.LyricsFormatter;

/** Sequence.PPQ */
public abstract class MidiSequence {
  static final Charset charset = StandardCharsets.UTF_8;

  // pretty bad design
  public static Sequence createFrom(MidiSequence midiSequence) throws InvalidMidiDataException {
    return midiSequence.getSequence();
  }

  private static MetaMessage fromString(int id, String string) throws InvalidMidiDataException {
    MetaMessage metaMessage = new MetaMessage();
    byte[] myByte = string.getBytes(charset);
    metaMessage.setMessage(id, myByte, myByte.length);
    return metaMessage;
  }

  final Score myScore;
  final List<Voice> voices;
  // ---
  /** track0 is used for tempo, meter, tonic, text
   * also: some sequencing requires note_off events to be in track0,
   * since simultaneous note_off needs to advance note_on events of the same pitch */
  protected Track track0; // design is bad
  protected List<Track> tracks; // design is bad
  // ---
  private SortedMap<Integer, Scalar> extraTempo = Collections.emptySortedMap();
  private boolean withText = false;
  // ---
  private Map<Integer, NavigableMap<Integer, Set<Integer>>> nrpn = new HashMap<>();
  private int nrpn_channel = 1; // Hauptwerk default

  protected MidiSequence(Score score, List<Voice> voices) {
    this.myScore = score;
    this.voices = voices;
  }

  /** implementation must not alter state of member variables, so that multiple calls return the same result
   * 
   * @return
   * @throws InvalidMidiDataException */
  private final Sequence getSequence() throws InvalidMidiDataException {
    // The tempo-based timing type, for which the resolution is expressed in pulses (ticks) per quarter note.
    Sequence sequence = new Sequence(Sequence.PPQ, myScore.quarter * ticksFactor()); // normalizes tempo
    track0 = sequence.createTrack();
    track0.add(createMidiEvent(fromString(Midi.TEXT, myScore.title), 0));
    track0.add(createMidiEvent(fromString(Midi.TEXT, myScore.comment), 0));
    track0.add(createMidiEvent(fromString(Midi.COPYRIGHT_NOTICE, "sequenced by " + ThePirateFugues.class.getSimpleName()), 0));
    // BEGIN: time signature
    {
      Meter meter = myScore.getMeter();
      // if (meter.isValid())
      {
        // int[] myInt = myScore.myDivision.meter(myScore.quarter);
        byte[] myByte = new byte[4]; // 0 is most significant byte, then 1 and 2
        myByte[0] = (byte) meter.num();// myInt[0];
        myByte[1] = Log.base(2).apply(RealScalar.of(meter.den())).number().byteValue();
        // The standard MIDI clock ticks every 24 times every quarter note (crotchet).
        // A value of 24 means that the metronome clicks once every quarter note.
        myByte[2] = 24;
        // This value specifies the number of 1/32nds of a note happen every MIDI quarter note.
        // It is usually 8 which means that a quarter note happens every quarter note.
        myByte[3] = 8;
        MetaMessage metaMessage = new MetaMessage();
        metaMessage.setMessage(Midi.TIME_SIGNATURE, myByte, myByte.length);
        track0.add(createMidiEvent(metaMessage, 0)); // at ticks=0
      }
      // else {
      // System.out.println(MidiSequence.class + " warning: meter " + meter + " invalid, TIME_SIGNATURE not encoded");
      // }
    }
    // END: time signature
    setTempoAt(myScore.bpm, 0); // at ticks=0
    // BEGIN: tonic
    final MidiEvent keySignatureEvent;
    {
      byte[] myByte = new byte[2]; // myByte[0] = type, myByte[1] = major/minor
      myByte[0] = (byte) myScore.keySignature.type();
      MetaMessage metaMessage = new MetaMessage();
      metaMessage.setMessage(Midi.KEY_SIGNATURE, myByte, myByte.length);
      keySignatureEvent = createMidiEvent(metaMessage, 0);
      track0.add(keySignatureEvent); // at ticks=0
    }
    // END: tonic
    {
      int total = voices.stream().mapToInt(voice -> voice.ticks()).max().orElse(0);
      int count = 0;
      for (NavigableMap<Integer, Set<Integer>> navigableMap : nrpn.values()) {
        navigableMap.put(total, Collections.emptySet());
        count += implementNrpnStream(navigableMap);
      }
      if (0 < count)
        track0.add(createMidiEvent(fromString(Midi.MARKER, "eof"), total + 1)); // otherwise a single stop might still be standing
    }
    // BEGIN: all voices
    tracks = new ArrayList<>();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(voices.size())) {
      Track track = sequence.createTrack();
      track.add(keySignatureEvent);
      tracks.add(track);
    }
    {
      int voice = 0;
      for (Voice myVoice : voices) {
        for (Entry<Integer, Torrent> entry : myVoice)
          play(voice, entry.getKey(), entry.getValue());
        ++voice;
      }
    }
    // END: all voices
    // BEGIN: vary tempo (after note-off events)
    for (Entry<Integer, Scalar> entry : extraTempo.entrySet())
      setTempoAt(entry.getValue(), entry.getKey());
    // END: vary tempo
    // ---
    if (withText) {
      for (int voice : IntRange.positive(voices.size()))
        mapText(tracks.get(voice), new LyricsFormatter(myScore.voices.get(voice).lyric, false), Midi.LYRICS);
      mapText(track0, new LyricsFormatter(myScore.text, false), Midi.TEXT);
    }
    return sequence;
  }

  public void setNrpnChannel(int nrpn_channel) {
    this.nrpn_channel = nrpn_channel;
  }

  /** @param hash is typically channel because the same nrpn affect all notes on channel
   * @param ticks
   * @param set */
  public void setNrpn(int hash, int ticks, Set<Integer> set) {
    if (!nrpn.containsKey(hash))
      nrpn.put(hash, new TreeMap<>());
    nrpn.get(hash).put(ticks, set);
  }

  private int implementNrpnStream(NavigableMap<Integer, Set<Integer>> navigableMap) throws InvalidMidiDataException {
    int count = 0;
    final int channel = nrpn_channel;
    Set<Integer> prev = Collections.emptySet();
    for (Entry<Integer, Set<Integer>> entry : navigableMap.entrySet()) {
      final int ticks = entry.getKey();
      Set<Integer> next = entry.getValue();
      for (int nrpn : prev)
        if (!next.contains(nrpn)) {
          int data = 0x0;
          track0.add(createMidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.NRPN_MSB, nrpn >> 7), ticks));
          track0.add(createMidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.NRPN_LSB, nrpn & 0x7f), ticks));
          track0.add(createMidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.DATA_ENTRY_MSB, data), ticks));
          ++count;
        }
      for (int nrpn : next)
        if (!prev.contains(nrpn)) {
          int data = 0x7f;
          track0.add(createMidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.NRPN_MSB, nrpn >> 7), ticks));
          track0.add(createMidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.NRPN_LSB, nrpn & 0x7f), ticks));
          track0.add(createMidiEvent(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.DATA_ENTRY_MSB, data), ticks));
          ++count;
        }
      prev = next;
    }
    return count;
  }

  protected final void setTempoAt(Scalar bpm, long ticks) throws InvalidMidiDataException {
    // System.out.println("TEMPO " + bpm + " " + ticks);
    // TODO
    int muq = (int) Math.round(60000000 / SI.PER_MINUTE.doubleValue(bpm));
    byte[] myByte = new byte[3]; // 0 is most significant byte, then 1 and 2
    myByte[2] = (byte) muq;
    muq >>= 8;
    myByte[1] = (byte) muq;
    muq >>= 8;
    myByte[0] = (byte) muq;
    MetaMessage metaMessage = new MetaMessage();
    metaMessage.setMessage(Midi.TEMPO, myByte, myByte.length);
    track0.add(createMidiEvent(metaMessage, ticks));
  }

  public void setExtraTempo(SortedMap<Integer, Scalar> sortedMap) {
    extraTempo = sortedMap;
  }

  public void setText(boolean myBoolean) {
    withText = myBoolean;
  }

  private void mapText(Track track, LyricsFormatter lyricsFormatter, final int id) throws InvalidMidiDataException {
    for (int pass : IntRange.positive(lyricsFormatter.max_pass))
      for (Entry<Integer, String> entry : lyricsFormatter.getMap(pass).entrySet())
        track.add(createMidiEvent(fromString(id, entry.getValue()), entry.getKey()));
  }

  protected abstract void play(int voice, int ticks, Torrent torrent) throws InvalidMidiDataException;

  protected int ticksFactor() {
    return 1;
  }

  protected final MidiEvent createMidiEvent(MidiMessage midiMessage, long ticks) {
    return new MidiEvent(midiMessage, ticks * ticksFactor());
  }

  protected final MidiEvent noteOffEvent(int channel, int pitch, int vel, long ticks) throws InvalidMidiDataException {
    return createMidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, channel, pitch, 0), ticks); // 0 instead of vel
  }
}
