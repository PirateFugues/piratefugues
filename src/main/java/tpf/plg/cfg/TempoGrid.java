// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.stream.IntStream;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.tensor.Scalar;
import eng.gui.ComponentFactory;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mod.AudioModel;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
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
          return scoreModel instanceof TagModel tagModel ? tagModel.sourceTag : null;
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
        SpinnerLabel<Scalar> spinnerLabel = SpinnerLabel.of(Score.atoms);
        spinnerLabel.addSpinnerListener(type -> {
          scoreModel.myScore.atom = type;
          /** notes might be convertible/non-convertible */
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), "length of ornamental notes");
        // mySpinnerLabel.setValueSafe(myScoreModel.myScore.atom);
        scoreModel.metaSubscribers.add(score -> spinnerLabel.setValue(score.atom));
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Fermata", "icon.frm.png", "effect of fermatas on tempo", firstLabelWidth));
      {
        SpinnerLabel<Scalar> spinnerLabel = SpinnerLabel.of(AudioModel.fermataFractions);
        spinnerLabel.addSpinnerListener(myFraction -> audioModel.fermataFraction = myFraction);
        spinnerLabel.setValue(audioModel.fermataFraction);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), "effect of fermatas on tempo");
      }
      jPanel.add(LayoutUtils.getSeparator());
      // ---
      jPanel.add(ComponentFactory.getJLabel("Ritard.", "icon.pc2.png", "ritardando", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(0, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> audioModel.ritardandoMeasures = myInteger);
        spinnerLabel.setValue(audioModel.ritardandoMeasures);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "ritardando (counting half measures)");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(0, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> audioModel.ritardandoReduction = myInteger);
        spinnerLabel.setValue(audioModel.ritardandoReduction);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(20, 28), "rate of tempo reduction");
      }
    }
  }
}
