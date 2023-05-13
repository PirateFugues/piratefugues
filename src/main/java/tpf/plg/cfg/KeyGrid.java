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

import ch.alpine.bridge.swing.SpinnerListener;
import sys.gui.ComponentFactory;
import sys.gui.SpinnerLabel;
import sys.gui.StandardMenu;
import tpf.dat.DiatonicDatabase;
import tpf.dat.KeyModeDatabase;
import tpf.dat.Tag;
import tpf.eng.KeyMode;
import tpf.eng.Note;
import tpf.eng.Tone;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.ScoreOps;
import tpf.eng.sca.KeySignature;
import tpf.eng.sca.Transpose;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;
import tpf.prj.bas.Conditioner;

class KeyGrid extends PanelGrid {
  SpinnerLabel<KeySignature> spinnerKeySignature = new SpinnerLabel<>();
  JLabel jLabelAccidentals = new JLabel("", SwingConstants.CENTER);
  SpinnerLabel<KeyMode> spinnerKeyMode = new SpinnerLabel<>();
  // ---
  SpinnerLabel<Integer> spinnerTranspose = new SpinnerLabel<>(myType -> {
    scoreModel.transpose = myType;
    updateLabels();
    scoreModel.requestTickedRepaint();
  });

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
        spinnerKeySignature.setArray(KeySignature.values());
        spinnerKeySignature.addToComponentReduced(jPanel, new Dimension(25, 28), "key signature");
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
        spinnerKeyMode.addSpinnerListener(myKeyMode -> {
          scoreModel.myScore.keyMode = myKeyMode;
          if (scoreModel instanceof TagModel)
            KeyModeDatabase.INSTANCE.setKeyMode(((TagModel) scoreModel).sourceTag, myKeyMode);
          scoreModel.cadenceModel.buildMap();
          scoreModel.cadenceModel.updateAll();
          scoreModel.updateCadenceLabels();
          scoreModel.requestTickedRepaint();
        });
        spinnerKeyMode.setArray(KeyMode.values());
        spinnerKeyMode.addToComponentReduced(jPanel, new Dimension(65, 28), "key modus");
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        JButton myJButton = ComponentFactory.getJButton("icon.efb.png", "go to highlight notes outside default scale of keysignature");
        myJButton.addActionListener(myActionEvent -> goToException());
        jPanel.add(myJButton);
      }
      jPanel.add(LayoutUtils.getSeparator());
      if (scoreModel instanceof TagModel) {
        TagModel myTagModel = (TagModel) scoreModel;
        DiatonicDatabase myDiatonicDatabase = DiatonicDatabase.getInstance();
        Tag myTag = myTagModel.sourceTag;
        if (myDiatonicDatabase.hasRequest(myTag)) {
          JToggleButton myJToggleButton = ComponentFactory.getJToggleButton("icon.ok-.png", "select if notes in score are diatonically correct");
          myJToggleButton.setPreferredSize(new Dimension(28, 28));
          myJToggleButton.setFocusable(false);
          myJToggleButton.setSelected(myDiatonicDatabase.getDiatonicPrecision(myTag));
          myJToggleButton.addActionListener(myActionEvent -> myDiatonicDatabase.setDiatonicPrecision(myTag, myJToggleButton.isSelected()));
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
      spinnerTranspose.setStream(IntStream.range(-24, 24 + 1).boxed()); // setStream(IntStream.rangeClosed(-24, 24).boxed());
      spinnerTranspose.setValueSafe(scoreModel.transpose);
      spinnerTranspose.setMenuEnabled(false);
      spinnerTranspose.addToComponentReduced(jPanel, new Dimension(25, 28), "transpose by semitones");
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
      Tone tone = entry.getValue().getTone();
      // FIXME TPF
      if (!scoreModel.heptaModel.getDodecatonicScaleAt(scoreEntry.ticks()).containsTone(tone)) {
        scoreModel.frameGroup.requestTicksVisible(scoreEntry.ticks());
        break;
      }
    }
  }

  private void updateLabels() {
    spinnerKeySignature.setValueSafe(scoreModel.myScore.keySignature);
    spinnerKeyMode.setValueSafe(scoreModel.myScore.keyMode);
    jLabelAccidentals.setText(scoreModel.myScore.keySignature.getAccidentalsUnicode());
    spinnerTranspose.setValueSafe(scoreModel.transpose);
  }
}
