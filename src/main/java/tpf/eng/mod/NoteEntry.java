// code by jph
package tpf.eng.mod;

import mid.Midi;
import tpf.eng.Note;

class NoteEntry {
  final int prev_ticks;
  final Note prev_note;
  /** modifiable */
  int next_ticks;
  final Note next_note;
  // ---
  /** scaled between 0 ... 1 */
  double velocity;

  NoteEntry(int prev_ticks, Note prev_note, int next_ticks, Note next_note) {
    this.prev_ticks = prev_ticks;
    this.prev_note = prev_note;
    // System.out.println(this.prev_myNote);
    this.next_ticks = next_ticks;
    this.next_note = next_note;
  }

  int getMidiVelocity() {
    return Midi.crop((int) Math.round(velocity * 127));
  }
}
