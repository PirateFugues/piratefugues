// code by jph
package tpf.mid;

import java.nio.ByteBuffer;
import java.util.Set;
import java.util.stream.Stream;

import javax.sound.midi.ShortMessage;
import javax.sound.midi.SysexMessage;

import mid.Midi;
import mid.rmi.MidiLocal;
import tpf.eng.mus.Joint;
import tpf.eng.mus.Link;
import tpf.eng.mus.Relation;

public class MidiLive {
  private static final long realtime = -1; // better now than never

  // ---
  public static void play(Relation relation, int transpose, int velocity, int channel) {
    play(new Joint(Stream.of(relation)), transpose, velocity, channel);
  }

  /** @param joint not untypical to contain only one {@link Relation}
   * @param myPlayback
   * @param transpose */
  public static void play(Joint joint, int transpose, int velocity, int channel) {
    try {
      int vel = velocity;
      // Receiver myReceiver = MidiOut.instance.getReceiver();
      // ---
      Set<Integer> hold = joint.getInteger0Set(Link.HOLD);
      for (int myInt : joint.getInteger0Set(Link.KILL))
        if (!hold.contains(myInt))
          MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.NOTE_OFF, channel, Midi.MIDDLE_C4 + myInt + transpose, vel), realtime);
      // ---
      for (Relation relation : joint)
        switch (relation.link) {
        case LIVE:
          MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.NOTE_ON, channel, Midi.MIDDLE_C4 + relation.integer0 + transpose, vel),
              realtime);
          break;
        case JUMP:
          MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.NOTE_OFF, channel, Midi.MIDDLE_C4 + relation.integer0 + transpose, vel),
              realtime);
          MidiLocal.INSTANCE.getMidiOutput()
              .send(new ShortMessage(ShortMessage.NOTE_ON, channel, Midi.MIDDLE_C4 + relation.integer0 + relation.integer1 + transpose, vel), realtime);
          break;
        default:
          break;
        }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** used for piano pedals, but also control of Soundiron Choir
   * 
   * @param channel
   * @param command
   * @param value */
  public static void sendControlChange(int channel, int command, int value) {
    try {
      // Receiver myReceiver = MidiOut.instance.getReceiver();
      MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, command, value), realtime);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  /** used by Hauptwerk
   * 
   * @param channel
   * @param nrpn
   * @param data */
  public static void sendNrpnAndData(int channel, int nrpn, int data) {
    try {
      // Receiver myReceiver = MidiOut.instance.getReceiver();
      MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.NRPN_MSB, nrpn >> 7), realtime);
      MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.NRPN_LSB, nrpn & 0x7f), realtime);
      MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.CONTROL_CHANGE, channel, Midi.DATA_ENTRY_MSB, data), realtime);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** for piano */
  public static void sustainPedal(boolean myBoolean) {
    sendControlChange(0, Midi.SUSTAIN_PEDAL, myBoolean ? 127 : 0);
  }

  public static void sostenutoPedal(boolean myBoolean) {
    sendControlChange(0, Midi.SOSTENUTO_PEDAL, myBoolean ? 127 : 0);
  }

  public static void softPedal(boolean myBoolean) {
    sendControlChange(0, Midi.SOFT_PEDAL, myBoolean ? 127 : 0);
  }

  /** @param channel
   * @param value 0, ..., 16383, and 8192 is no bending */
  public static void sendPitchBend(int channel, short value) {
    try {
      // Receiver myReceiver = MidiOut.instance.getReceiver();
      MidiLocal.INSTANCE.getMidiOutput().send(new ShortMessage(ShortMessage.PITCH_BEND, channel, value & 0x7f, value >> 7), realtime);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** @param pitch -48 ... 48
   * @param value -16383 ... 16383 */
  public static void sendTuneKey(final int pitch, short value) {
    byte[] myByte = new byte[8 + 4];
    ByteBuffer byteBuffer = ByteBuffer.wrap(myByte);
    byteBuffer.put((byte) Midi.SYSTEM_EXCLUSIVE);
    byteBuffer.put((byte) 0x7f);
    byteBuffer.put((byte) 0); // device id
    byteBuffer.put((byte) 8);
    byteBuffer.put((byte) 2);
    byteBuffer.put((byte) 0); // program
    byteBuffer.put((byte) 1); // number of changes
    int key = Midi.MIDDLE_C4 + pitch;
    byteBuffer.put((byte) key);
    if (value < 0) {
      value = (short) (0x3fff - value);
      --key;
    }
    byteBuffer.put((byte) key);
    byteBuffer.put((byte) ((value >> 7) & 0x7f));
    byteBuffer.put((byte) (value & 0x7f));
    byteBuffer.put((byte) 0xf7); // EOX
    // System.out.println("sending " + FriendlyFormat.hexString(myByte, 0, myByte.length, " %02x"));
    try {
      // Receiver myReceiver = MidiOut.instance.getReceiver();
      MidiLocal.INSTANCE.getMidiOutput().send(new SysexMessage(myByte, myByte.length), realtime);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
