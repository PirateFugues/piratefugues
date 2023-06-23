// code by jph
package tpf.mid.seq;

import java.io.File;

import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

import mid.Midi;
import sys.Filename;
import sys.mat.IntRange;
import tpf.enc.MidiFormat;

public class MidiSafemode {
  private final Sequence sequence;

  /** removes events that are: SYSTEM_EXCLUSIVE, SEQUENCER_EXCLUSIVE, ALT_SUSTAIN_PEDAL
   * 
   * @param sequence
   * @return mySequence without the events listed above
   * @throws Exception */
  private MidiSafemode(Sequence sequence) throws Exception {
    this.sequence = sequence;
    for (Track myTrack : sequence.getTracks()) {
      for (int index : IntRange.positive(myTrack.size())) {
        MidiEvent midiEvent = myTrack.get(index);
        MidiMessage midiMessage = midiEvent.getMessage();
        byte[] myByte = midiMessage.getMessage();
        boolean myBoolean = true;
        switch (myByte[0] & 0xf0) { // as "command value"
        case ShortMessage.NOTE_OFF: // 0x80
          break;
        case ShortMessage.NOTE_ON: // 0x90
          break;
        case ShortMessage.POLY_PRESSURE: // 0xa0
          break;
        case ShortMessage.CONTROL_CHANGE: // 0xb0
          switch (myByte[1] & 0xff) {
          case Midi.DATA_ENTRY_MSB:
            break;
          case Midi.VOLUME:
            break;
          case Midi.SUSTAIN_PEDAL:
            break;
          case Midi.SOSTENUTO_PEDAL:
            break;
          case Midi.SOFT_PEDAL:
            break;
          case Midi.HARMONIC_PEDAL:
            myBoolean = false;
            break;
          case Midi.EFFECTS_1_DEPTH:
            break;
          case Midi.EFFECTS_3_DEPTH:
            break;
          case Midi.NRPN_LSB:
            break;
          case Midi.NRPN_MSB:
            break;
          case Midi.ALL_NOTES_OFF:
            break;
          default:
            break;
          }
          break;
        case ShortMessage.PROGRAM_CHANGE: // 0xc0
          break;
        case ShortMessage.CHANNEL_PRESSURE: // 0xd0
          break;
        case ShortMessage.PITCH_BEND: // 0xe0 pitch wheel change
          break;
        case 0xf0: // e.g. 0xff
          switch (myByte[0] & 0xff) { // as "status byte"
          case Midi.SYSTEM_EXCLUSIVE: // System_Exclusive
            myBoolean = false;
            break;
          case ShortMessage.MIDI_TIME_CODE: // 0xf1
            break;
          case ShortMessage.SONG_POSITION_POINTER: // 0xf2
            break;
          case ShortMessage.SONG_SELECT: // 0xf3
            break;
          case ShortMessage.TUNE_REQUEST: // 0xf6
            break;
          case ShortMessage.END_OF_EXCLUSIVE: // 0xf7
            break;
          case ShortMessage.TIMING_CLOCK: // 0xf8
            break;
          case ShortMessage.START: // 0xfa
            break;
          case ShortMessage.CONTINUE: // 0xfb
            break;
          case ShortMessage.STOP: // 0xfc
            break;
          // 0xfd undefined (reserved)
          case ShortMessage.ACTIVE_SENSING: // 0xfe
            break;
          case ShortMessage.SYSTEM_RESET: // 0xff
            switch (myByte[1] & 0xff) { //
            case Midi.CHANNEL_PREFIX:
              break;
            case Midi.PORT:
              break;
            case Midi.TRACK_END:
              break;
            case Midi.TEMPO:
              break;
            case Midi.SMPTE_OFFSET:
              break;
            case Midi.TIME_SIGNATURE:
              break;
            case Midi.KEY_SIGNATURE:
              break;
            case Midi.SEQUENCER_SPECIFIC:
              myBoolean = false;
              break;
            case Midi.TEXT:
            case Midi.COPYRIGHT_NOTICE:
            case Midi.TRACK_NAME:
            case Midi.INSTRUMENT_NAME:
            case Midi.MARKER:
            case Midi.CUE_POINT:
              break;
            default:
              break;
            }
            break;
          }
          break;
        }
        if (!myBoolean) {
          boolean flag = myTrack.remove(midiEvent);
          if (flag)
            --index;
          else
            throw new RuntimeException("remove failed");
        }
      }
    }
  }

  /** @param file midi file
   * @throws Exception if file is corrupt */
  public static Sequence getSequence(File file) throws Exception {
    return new MidiSafemode(MidiSystem.getSequence(file)).sequence;
  }

  public static void defaultExport(File file) throws Exception {
    MidiFormat.write(MidiSafemode.getSequence(file), new Filename(file).withExtension("safemode.mid"));
  }
}
