// code by jph
package tpf.plg.cfg;

import java.util.stream.IntStream;

import javax.swing.JPanel;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.Scalar;
import tpf.dat.Tag;
import tpf.eng.mod.AdvAudioModel;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.gui.ComponentFactory;
import tpf.mid.gui.ControlBPM;
import tpf.plg.PanelGrid;

class TempoGrid extends PanelGrid {
  final AdvAudioModel audioModel;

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
      jPanel.add(ComponentFactory.createJLabel("Trill", "icon.mor.png", "tempo of ornaments", firstLabelWidth));
      {
        SpinnerLabel<Scalar> spinnerLabel = SpinnerLabel.of(Score.ATOMS);
        spinnerLabel.addSpinnerListener(type -> {
          scoreModel.myScore.atom = type;
          /** notes might be convertible/non-convertible */
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.addToComponent(jPanel, "length of ornamental notes");
        // mySpinnerLabel.setValueSafe(myScoreModel.myScore.atom);
        scoreModel.metaSubscribers.add(score -> spinnerLabel.setValue(score.atom));
      }
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Fermata", "icon.frm.png", "effect of fermatas on tempo", firstLabelWidth));
      {
        SpinnerLabel<Scalar> spinnerLabel = SpinnerLabel.of(AdvAudioModel.fermataFractions);
        spinnerLabel.addSpinnerListener(myFraction -> audioModel.fermataFraction = myFraction);
        spinnerLabel.setValue(audioModel.fermataFraction);
        spinnerLabel.addToComponent(jPanel, "effect of fermatas on tempo");
      }
      jPanel.add(ComponentFactory.createSeparator());
      // ---
      jPanel.add(ComponentFactory.createJLabel("Ritard.", "icon.pc2.png", "ritardando", firstLabelWidth));
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(0, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> audioModel.ritardandoMeasures = myInteger);
        spinnerLabel.setValue(audioModel.ritardandoMeasures);
        spinnerLabel.addToComponent(jPanel, "ritardando (counting half measures)");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(0, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> audioModel.ritardandoReduction = myInteger);
        spinnerLabel.setValue(audioModel.ritardandoReduction);
        spinnerLabel.addToComponent(jPanel, "rate of tempo reduction");
      }
    }
  }
}
