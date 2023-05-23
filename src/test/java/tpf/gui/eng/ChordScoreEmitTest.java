// code by jph
package tpf.gui.eng;

import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Score;
import tpf.mid.cho.ChordScoreEmit;
import tpf.mid.seq.MidiCompiler;
import tpf.mid.vst.PianoteqPreset;

class ChordScoreEmitTest {
  public static void main(String[] args) {
    Score myScore = ScoreIO.read(Tag.findByTitle("bwv0848_2"));
    Score myScoreC = ChordScoreEmit.neutralize(myScore, PianoteqPreset.getInstance().createChordScore(), 80);
    // reduction(myScore, new BalancedChordScore(2, 0), 80);
    MidiCompiler.play(myScoreC, 40, myScoreC.ticks());
  }
}
