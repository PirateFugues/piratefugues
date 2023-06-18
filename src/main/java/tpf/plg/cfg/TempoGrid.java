// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.stream.IntStream;

import javax.swing.JPanel;

import ch.alpine.tensor.Scalar;
import sys.gui.ComponentFactory;
import tpf.dat.Tag;
import tpf.dep.SpinnerLabelOld;
import tpf.eng.mod.AudioModel;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.Score;
import tpf.mid.gui.ControlBPM;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

class TempoGrid extends PanelGrid {
  final AudioModel audioModel;

  TempoGrid(ScoreModel scoreModel) {
    super(3);
    audioModel = scoreModel.audioModel;
    {
      JPanel jPanel = addPanel();
      ControlBPM controlBPM = new ControlBPM() {
        @Override
        public Score getScore() {
          return scoreModel.myScore;
        }

        @Override
        public Tag getTag() {
          return scoreModel instanceof TagModel ? ((TagModel) scoreModel).sourceTag : null;
        }
      };
      controlBPM.setPanelAlwaysVisible(true);
      scoreModel.metaSubscribers.add(score -> controlBPM.setBPM(score.bpm));
      jPanel.add(controlBPM.jPanel);
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Trill", "icon.mor.png", "tempo of ornaments", firstLabelWidth));
      {
        SpinnerLabelOld<Scalar> spinnerLabel = new SpinnerLabelOld<>(type -> {
          scoreModel.myScore.atom = type;
          /** notes might be convertible/non-convertible */
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setList(Score.atoms);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), "length of ornamental notes");
        // mySpinnerLabel.setValueSafe(myScoreModel.myScore.atom);
        scoreModel.metaSubscribers.add(score -> spinnerLabel.setValueSafe(score.atom));
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Fermata", "icon.frm.png", "effect of fermatas on tempo", firstLabelWidth));
      {
        SpinnerLabelOld<Scalar> spinnerLabel = new SpinnerLabelOld<>(myFraction -> audioModel.fermataFraction = myFraction);
        spinnerLabel.setList(AudioModel.fermataFractions);
        spinnerLabel.setValueSafe(audioModel.fermataFraction);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), "effect of fermatas on tempo");
      }
      jPanel.add(LayoutUtils.getSeparator());
      // ---
      jPanel.add(ComponentFactory.getJLabel("Ritard.", "icon.pc2.png", "ritardando", firstLabelWidth));
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myInteger -> audioModel.ritardandoMeasures = myInteger);
        spinnerLabel.setStream(IntStream.range(0, 10 + 1).boxed()); // setStream(IntStream.rangeClosed(0, 10).boxed());
        spinnerLabel.setValueSafe(audioModel.ritardandoMeasures);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "ritardando (counting half measures)");
      }
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myInteger -> audioModel.ritardandoReduction = myInteger);
        spinnerLabel.setStream(IntStream.range(0, 10 + 1).boxed()); // setStream(IntStream.rangeClosed(0, 10).boxed());
        spinnerLabel.setValueSafe(audioModel.ritardandoReduction);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "rate of tempo reduction");
      }
    }
  }
}
