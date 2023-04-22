// code by jph
package tpf.mid.seq;

import java.io.File;
import java.util.List;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import mid.Midi;
import tpf.enc.MidiFormat;
import tpf.eng.Note;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

/** Each voice has own track and channel for convenient sheet reconstruction.
 * Note off events are stored in same track as note on events.
 * 
 * Also works for playback in Ivory II. */
public class VoicedSequence extends MidiSequence {
  public static VoicedSequence create(Score score, List<Voice> voices) {
    return new VoicedSequence(score, voices);
  }

  public VoicedSequence(Score score, List<Voice> voices) {
    super(score, voices);
  }

  @Override
  protected final void play(int voice, int ticks, Torrent torrent) throws InvalidMidiDataException {
    Track track = tracks.get(voice); // voice==0 retrieves track1 etc. (because track0 is reserved)
    final int channel = voice;
    for (Note note : torrent) {
      int pitch = Midi.crop(Midi.MIDDLE_C4 + note.getTone().pitch); // + myScore.transpose valid range taken from MidiChannel.noteOn
      int vel = 64; // ??? myTorrent.myAttributes.velocity;
      track.add(createMidiEvent(new ShortMessage(ShortMessage.NOTE_ON, channel, pitch, vel), ticks));
      ticks += note.getTicks();
      track.add(noteOffEvent(channel, pitch, vel, ticks));
    }
  }

  // only used in zip format
  public static void bulk(File root, String string, Score score) {
    try {
      int center = 480 / score.quarter;
      // for (int factor : new int[] { center * 4 / 5, center, center * 5 / 4 }) {
      for (int factor : new int[] { center }) {
        // Sequence mySequence = MidiSequence.createFrom(new RealtimeSequence(myScore, factor));
        Sequence sequence = MidiSequence.createFrom(new VoicedSequence(score, score.voices));
        File file = new File(root, String.format("%s-%03d.mid", string, factor));
        MidiFormat.write(sequence, file);
        // System.out.println(myFile);
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
