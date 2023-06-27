// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map.Entry;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.bridge.swing.SpinnerListener;
import eng.KeyMode;
import eng.KeySignature;
import eng.Note;
import eng.ScoreEntry;
import eng.Tone;
import eng.gui.ComponentFactory;
import eng.scr.Score;
import sys.gui.StandardMenu;
import tpf.dat.DiatonicDatabase;
import tpf.dat.KeyModeDatabase;
import tpf.dat.Tag;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.ScoreOps;
import tpf.eng.sca.Transpose;
import tpf.plg.LayoutUtils;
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
        jPanel.add(ComponentFactory.getJLabel("Key", "icon.key.png", null, firstLabelWidth));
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
      jPanel.add(LayoutUtils.getSeparator());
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
      jPanel.add(LayoutUtils.getSeparator());
      {
        JButton myJButton = ComponentFactory.getJButton("icon.efb.png", "go to highlight notes outside default scale of keysignature");
        myJButton.addActionListener(myActionEvent -> goToException());
        jPanel.add(myJButton);
      }
      jPanel.add(LayoutUtils.getSeparator());
      if (scoreModel instanceof TagModel tagModel) {
        DiatonicDatabase myDiatonicDatabase = DiatonicDatabase.getInstance();
        Tag tag = tagModel.sourceTag;
        if (myDiatonicDatabase.hasRequest(tag)) {
          JToggleButton myJToggleButton = ComponentFactory.getJToggleButton("icon.ok-.png", "select if notes in score are diatonically correct");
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
        jButton.addActionListener(myActionEvent -> createMenu(jButton));
        jPanel.add(jButton); // ComponentFactory.getIcon("icon.arg.gif")
      }
      // spinnerTranspose.setStream(); // setStream(IntStream.rangeClosed(-24, 24).boxed());
      spinnerTranspose.addSpinnerListener(myType -> {
        scoreModel.transpose = myType;
        updateLabels();
        scoreModel.requestTickedRepaint();
      });
      spinnerTranspose.setValue(scoreModel.transpose);
      spinnerTranspose.setMenuEnabled(false);
      spinnerTranspose.addToComponent(jPanel, "transpose by semitones");
    }
    scoreModel.metaSubscribers.add(myScore -> updateLabels());
  }

  private void createMenu(JButton jButton) {
    new StandardMenu() {
      @Override
      public void design(JPopupMenu jPopupMenu) {
        Score score = scoreModel.myScore;
        for (Transpose transpose : Transpose.getValid(scoreModel.transpose, score.keySignature.type(), ScoreOps.getTones(score))) {
          JMenuItem jMenuItem = new JMenuItem(transpose.getDescription(score.keySignature));
          jMenuItem.addActionListener(actionEvent -> {
            transpose.scoreInstance(score);
            scoreModel.transpose = 0;
            scoreModel.cadenceModel.buildMap();
            scoreModel.cadenceModel.repaintRows();
            updateLabels();
            scoreModel.fireChange(0, score.ticks());
          });
          jPopupMenu.add(jMenuItem);
        }
      }
    }.south(jButton);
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
    System.out.println("scoreModel.myScore.keyMode=" + scoreModel.myScore.keyMode());
    spinnerKeyMode.setValue(scoreModel.myScore.keyMode());
    jLabelAccidentals.setText(scoreModel.myScore.keySignature.getAccidentalsUnicode());
    spinnerTranspose.setValue(scoreModel.transpose);
  }
}
