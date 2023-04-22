// code by jph
// http://computermusicresource.com/MIDI.Commands.html
package tpf.mid.seq;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import mid.Midi;
import tpf.eng.Note;
import tpf.eng.mus.Joint;
import tpf.eng.mus.Link;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

/** sequencing optimized for playback with
 * 1) Propellerhead Reason 5;
 * 2) Hauptwerk.
 * note off events are stored in track0.
 * channels are shared based on instrumentation.
 * held notes are respected.
 * for correct playback with Synthogy Ivory 2, each NOTE_ON is paired with a NOTE_OFF event (not required for Reason, Hauptwerk).
 * 
 * Previously: class was abstract, and EnsembleSequence and MaterialEnsembleSequence were implementations. */
public class PostponedSequence extends MidiSequence {
  public static PostponedSequence create(Score score, List<Voice> voices) {
    return new PostponedSequence(score, voices);
  }

  // channel -> ( pitch -> Set<ticks> )
  private final Map<Integer, Map<Integer, NavigableSet<Integer>>> noteOff = new HashMap<>();

  public PostponedSequence(Score score, List<Voice> voices) { // possibly replace by VoiceScore as soon as approved
    super(score, voices);
    // BEGIN: to prevent kill of held note
    final int ticks_total = voices.stream().mapToInt(Voice::ticks).max().orElse(0);
    // channel -> ( ticks -> Set<pitch> )
    Map<Integer, Map<Integer, Set<Integer>>> holdKill = new HashMap<>();
    voices.stream().mapToInt(voice -> voice.channel).distinct().sorted().forEach(channel -> {
      Map<Integer, Set<Integer>> map = new HashMap<>();
      ScoreJoint scoreJoint = new ScoreJoint1(onlyChannel(voices, channel), 0, ticks_total);
      for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet()) {
        int ticks = entry.getKey();
        Joint joint = entry.getValue();
        // System.out.println(ticks + " " + myJoint.myList);
        Set<Integer> hold = joint.getInteger0Set(Link.HOLD);
        Set<Integer> lift = new HashSet<>();
        lift.addAll(joint.getInteger0Set(Link.KILL));
        lift.addAll(joint.getInteger0Set(Link.JUMP));
        for (int pitch : lift)
          if (hold.contains(pitch)) {
            if (!map.containsKey(ticks))
              map.put(ticks, new HashSet<>());
            map.get(ticks).add(pitch);
          }
      }
      holdKill.put(channel, map);
      noteOff.put(channel, new HashMap<>());
    });
    // END: to prevent kill of held note
    // ---
    for (Voice voice : voices)
      for (Entry<Integer, Torrent> entry : voice) {
        int ticks = entry.getKey();
        Torrent torrent = entry.getValue();
        final int channel = voice.channel; // between 0 ... 15
        Map<Integer, Set<Integer>> map = holdKill.get(channel);
        Map<Integer, NavigableSet<Integer>> myOff = noteOff.get(channel);
        for (Note note : torrent) {
          ticks += note.getTicks();
          if (!(map.containsKey(ticks) && map.get(ticks).contains(note.getTone().pitch))) { // NOTE_OFF is allowed here
            if (!myOff.containsKey(note.getTone().pitch))
              myOff.put(note.getTone().pitch, new TreeSet<>());
            myOff.get(note.getTone().pitch).add(ticks);
          }
        }
      }
  }

  private static List<Voice> onlyChannel(List<Voice> voices, int channel) {
    return voices.stream().filter(voice -> voice.channel == channel).collect(Collectors.toList());
  }

  @Override
  protected void play(int voice, int ticks, Torrent torrent) throws InvalidMidiDataException {
    Track track = tracks.get(voice);
    int channel = voices.get(voice).channel; // between 0 ... 15
    int vel = Midi.crop(torrent.attributes.velocity);
    for (Note note : torrent) {
      int pitch = Midi.crop(Midi.MIDDLE_C4 + note.getTone().pitch); // + myScore.transpose valid range taken from MidiChannel.noteOn
      track.add(createMidiEvent(new ShortMessage(ShortMessage.NOTE_ON, channel, pitch, vel), //
          ticks)); // into track of voice
      track0.add(noteOffEvent(channel, pitch, vel, noteOff.get(channel).get(note.getTone().pitch).higher(ticks))); // into track 0
      ticks += note.getTicks();
    }
  }
}
