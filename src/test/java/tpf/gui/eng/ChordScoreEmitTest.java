// code by jph
package tpf.gui.eng;

import eng.scr.Score;
import eng.seq.MidiCompiler;
import eng.tri.cho.ChordScoreEmit;
import tpf.cfg.TpfLocal;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.mid.vst.PianoteqPreset;

enum ChordScoreEmitTest {
  ;
  public static void main(String[] args) {
    Score score = TagIO.read(Tag.findByTitle("bwv0848_2"));
    Score scoreC = ChordScoreEmit.neutralize(score, PianoteqPreset.getInstance().createChordScore(), 80);
    // reduction(myScore, new BalancedChordScore(2, 0), 80);
    
    MidiCompiler.play(TpfLocal.INSTANCE.getMidiPut(), scoreC, 40, scoreC.ticks());
  }
}
