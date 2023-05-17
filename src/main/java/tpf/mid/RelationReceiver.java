// code by jph
package tpf.mid;

import eng.Relation;
import mid.Midi;
import mid.rec.MidiMessageReceiver;

/** forwards midi events as relations */
public abstract class RelationReceiver extends MidiMessageReceiver {
  @Override
  public final void noteOn(int key, int velocity, long timestamp_ms) {
    process(Relation.live(key - Midi.MIDDLE_C4), timestamp_ms);
  }

  @Override
  public final void noteOff(int key, long timestamp_ms) {
    process(Relation.kill(key - Midi.MIDDLE_C4), timestamp_ms);
  }

  public abstract void process(Relation relation, long timestamp_ms);
}
