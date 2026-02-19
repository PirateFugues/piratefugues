// code by jph
package tpf.gui.eng;

import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.cho.ChordScoreEmit;
import tpf.cfg.TpfLocal;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.mid.vst.MidiCompiler;
import tpf.mid.vst.PianoteqPreset;

enum ChordScoreEmitTest {
  ;
  public static void main(String[] args) {
    Score score = TagIO.read(Tag.findByTitle("bwv0848_2"));
    Score scoreC = ChordScoreEmit.neutralize(score, PianoteqPreset.getInstance().createChordScore(), 80);
    // reduction(myScore, new BalancedChordScore(2, 0), 80);
    TpfLocal.INSTANCE.getMidiPut().startSequence(MidiCompiler.play(scoreC, 40, scoreC.ticks()));
  }
}
