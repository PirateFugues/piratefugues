// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map.Entry;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.bridge.swing.SpinnerListener;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Naturs;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreOps;
import ch.alpine.sonata.utl.ScoreTranspose;
import tpf.dat.DiatonicDatabase;
import tpf.dat.KeyModeDatabase;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;
import tpf.prj.bas.Conditioner;

class KeyGrid extends PanelGrid {
  SpinnerLabel<KeySignature> spinnerKeySignature = SpinnerLabel.of(KeySignature.values());
  JLabel jLabelAccidentals = new JLabel("", SwingConstants.CENTER);
  SpinnerLabel<KeyMode> spinnerKeyMode = SpinnerLabel.of(KeyMode.values());
  // ---
  SpinnerLabel<Integer> spinnerTranspose = SpinnerLabel.of(IntStream.range(-24, 24 + 1).boxed().toList());

  KeyGrid(ScoreModel scoreModel) {
    super(2);
    this.scoreModel = scoreModel;
    { // BEGIN: key signature
      JPanel jPanel = addPanel();
      {
        jPanel.add(ComponentFactory.createJLabel("Key", "icon.key.png", null, firstLabelWidth));
        spinnerKeySignature.addSpinnerListener(keySignature -> {
          scoreModel.myScore.keySignature = keySignature;
          scoreModel.cadenceModel.buildMap();
          scoreModel.cadenceModel.updateAll();
          scoreModel.updateCadenceLabels(); // myScoreModel.myCadenceModel.repaintRows();
          updateLabels();
          scoreModel.fireChange(0, 0);
        });
        spinnerKeySignature.addSpinnerListener(new SpinnerListener<KeySignature>() {
          boolean fused = true;

          @Override
          public void spun(KeySignature myType) {
            if (!Conditioner.getInstance().isEmpty() && fused) {
              fused = false;
              JOptionPane.showMessageDialog(null, //
                  "Please don't forget to reload database\n\u3000once the key signature is changed.", //
                  "Conditioner out-of-sync", JOptionPane.INFORMATION_MESSAGE);
            }
          }
        });
        spinnerKeySignature.setCyclic(true);
        spinnerKeySignature.addToComponent(jPanel, "key signature");
      }
      {
        jLabelAccidentals.setOpaque(true);
        jLabelAccidentals.setToolTipText("accidentals (derived from key signature)");
        jLabelAccidentals.setPreferredSize(new Dimension(30, 28)); // 16
        jPanel.add(jLabelAccidentals);
      }
      jPanel.add(ComponentFactory.createSeparator());
      {
        spinnerKeyMode.setMenuHover(true);
        spinnerKeyMode.addSpinnerListener(scoreModel.myScore::setKeyMode);
        spinnerKeyMode.addSpinnerListener(myKeyMode -> {
          if (scoreModel instanceof TagModel tagModel)
            KeyModeDatabase.INSTANCE.setKeyMode(tagModel.sourceTag, myKeyMode);
          scoreModel.cadenceModel.buildMap();
          scoreModel.cadenceModel.updateAll();
          scoreModel.updateCadenceLabels();
          scoreModel.requestTickedRepaint();
        });
        spinnerKeyMode.addToComponent(jPanel, "key modus");
      }
      jPanel.add(ComponentFactory.createSeparator());
      {
        JButton myJButton = ComponentFactory.createJButton("icon.efb.png", "go to highlight notes outside default scale of keysignature");
        myJButton.addActionListener(myActionEvent -> goToException());
        jPanel.add(myJButton);
      }
      jPanel.add(ComponentFactory.createSeparator());
      if (scoreModel instanceof TagModel tagModel) {
        DiatonicDatabase myDiatonicDatabase = DiatonicDatabase.getInstance();
        Tag tag = tagModel.sourceTag;
        if (myDiatonicDatabase.hasRequest(tag)) {
          JToggleButton myJToggleButton = ComponentFactory.createJToggleButton("icon.ok-.png", "select if notes in score are diatonically correct");
          myJToggleButton.setPreferredSize(new Dimension(28, 28));
          myJToggleButton.setFocusable(false);
          myJToggleButton.setSelected(myDiatonicDatabase.getDiatonicPrecision(tag));
          myJToggleButton.addActionListener(myActionEvent -> myDiatonicDatabase.setDiatonicPrecision(tag, myJToggleButton.isSelected()));
          jPanel.add(myJToggleButton);
        }
      }
    }
    { // BEGIN: transpose
      JPanel jPanel = addPanel();
      {
        JButton jButton = new JButton("Transpose");
        jButton.setFocusable(false);
        jButton.setHorizontalAlignment(SwingConstants.LEFT);
        jButton.setMargin(new Insets(0, 0, 0, 0));
        jButton.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        jButton.setPreferredSize(new Dimension(firstLabelWidth, 28));
        jButton.addActionListener(actionEvent -> {
          int pitch_delta = spinnerTranspose.getValue();
          Score score = scoreModel.myScore;
          KeySignature keySignature = Naturs.keySignature(Natur.fromPitch(score.keySignature.tonic() + pitch_delta));
          ScoreTranspose transpose = new ScoreTranspose(keySignature, pitch_delta);
          transpose.scoreInstance(score);
          spinnerTranspose.setValue(0);
          scoreModel.cadenceModel.buildMap();
          scoreModel.cadenceModel.repaintRows();
          updateLabels();
          scoreModel.fireChange(0, score.ticks());
        });
        jPanel.add(jButton); // ComponentFactory.getIcon("icon.arg.gif")
      }
      spinnerTranspose.setValue(0);
      spinnerTranspose.addToComponent(jPanel, "transpose by semitones");
    }
    scoreModel.metaSubscribers.add(myScore -> updateLabels());
  }

  private void goToException() {
    for (Entry<ScoreEntry, Note> entry : ScoreOps.getNoteEntries(scoreModel.myScore).entrySet()) {
      ScoreEntry scoreEntry = entry.getKey();
      Tone tone = entry.getValue().tone();
      // FIXME TPF
      // if (!scoreModel.heptaModel.getDodecatonicScaleAt(scoreEntry.ticks()).containsExact(tone.diatoneAlter())) {
      // scoreModel.frameGroup.requestTicksVisible(scoreEntry.ticks());
      // break;
      // }
    }
  }

  private void updateLabels() {
    spinnerKeySignature.setValue(scoreModel.myScore.keySignature);
    // System.out.println("scoreModel.myScore.keyMode=" + scoreModel.myScore.keyMode());
    spinnerKeyMode.setValue(scoreModel.myScore.keyMode());
    jLabelAccidentals.setText(scoreModel.myScore.keySignature.getAccidentalsUnicode());
  }
}
