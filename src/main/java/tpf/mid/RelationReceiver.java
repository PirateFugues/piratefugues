// code by jph
package tpf.mid;

import mid.Midi;
import mid.rec.MidiMessageReceiver;
import tpf.eng.mus.Relation;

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
