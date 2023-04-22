// code by jph
package mid.rmi;

import javax.sound.midi.MidiMessage;

/* package */ class CloneableMidiMessage extends MidiMessage {
  CloneableMidiMessage(byte[] data) {
    super(data);
  }

  @Override // from Cloneable
  public Object clone() {
    throw new UnsupportedOperationException();
  }
}