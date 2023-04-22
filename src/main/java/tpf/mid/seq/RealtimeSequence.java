// code by jph
package tpf.mid.seq;

import java.util.List;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import mid.Midi;
import tpf.eng.Note;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

public class RealtimeSequence extends MidiSequence {
  public static RealtimeSequence create(Score score, List<Voice> voices) {
    return new RealtimeSequence(score, voices);
  }

  RealtimeSequence(Score score, List<Voice> voices) { // possibly replace by VoiceScore as soon as approved
    super(score, voices);
  }

  @Override
  protected void play(int voice, int ticks, Torrent torrent) throws InvalidMidiDataException {
    Track track = tracks.get(voice);
    int channel = voices.get(voice).channel; // between 0 ... 15
    int vel = Midi.crop(torrent.attributes.velocity);
    for (Note note : torrent) {
      int pitch = Midi.crop(Midi.MIDDLE_C4 + note.getTone().pitch); // + myScore.transpose valid range taken from MidiChannel.noteOn
      track.add(createMidiEvent(new ShortMessage(ShortMessage.NOTE_ON, channel, pitch, vel), ticks)); // into track of voice
      ticks += note.getTicks();
      track0.add(noteOffEvent(channel, pitch, vel, ticks)); // into track 0
    }
  }
}
