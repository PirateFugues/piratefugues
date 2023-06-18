// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.Arrays;
import java.util.stream.IntStream;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import eng.Dynamics;
import sys.gui.ComponentFactory;
import tpf.dep.SpinnerLabelOld;
import tpf.eng.mod.AudioModel;
import tpf.eng.mod.ScoreModel;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

class PlaybackGrid extends PanelGrid {
  public static final ImageIcon met1 = ComponentFactory.getIcon("icon.met.png");
  public static final ImageIcon met0 = ComponentFactory.getIcon("icon.met_0.png");

  PlaybackGrid(ScoreModel scoreModel) {
    super(3);
    AudioModel audioModel = scoreModel.audioModel;
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Extra", "icon.mis.png", null, firstLabelWidth));
      {
        JToggleButton jToggleButton = LayoutUtils.getJToggleButtonSmall( //
            ComponentFactory.getIcon("icon.mor.png"), "playback with trills");
        // LayoutUtils.getJToggleButton();
        // myJToggleButton.setText("Trill");
        // myJToggleButton.setIcon(ComponentFactory.getIcon("icon.mor.png"));
        // myJToggleButton.setToolTipText("playback with trills");
        // myJToggleButton.setPreferredSize(new Dimension(icon_width, 28));
        jToggleButton.setSelected(audioModel.playshake);
        jToggleButton.addActionListener(myActionEvent -> audioModel.playshake = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
      {
        JToggleButton jToggleButton = LayoutUtils.getJToggleButtonSmall( //
            ComponentFactory.getIcon("icon.hrp.png"), "playback with chords");
        // LayoutUtils.getJToggleButton();
        // myJToggleButton.setIcon(ComponentFactory.getIcon("icon.hrp.png"));
        // myJToggleButton.setText("Chords");
        // myJToggleButton.setToolTipText("playback with chords");
        // myJToggleButton.setPreferredSize(new Dimension(icon_width, 28));
        jToggleButton.setSelected(audioModel.accompany);
        jToggleButton.addActionListener(myActionEvent -> audioModel.accompany = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
      {
        JToggleButton jToggleButton = LayoutUtils.getJToggleButtonSmall( //
            ComponentFactory.getIcon("icon.6st.png"), "playback with figured bass");
        // LayoutUtils.getJToggleButton();
        // myJToggleButton.setIcon(ComponentFactory.getIcon("icon.6st.png"));
        // // myJToggleButton.setText("F-Bass");
        // myJToggleButton.setToolTipText("playback with figured bass");
        // myJToggleButton.setPreferredSize(new Dimension(icon_width, 28));
        jToggleButton.setSelected(audioModel.figuredbass);
        jToggleButton.addActionListener(myActionEvent -> audioModel.figuredbass = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.chordVelocity = myType);
        spinnerLabel.setStream(IntStream.range(-50, 50 + 1).boxed()); // .setStream(IntStream.rangeClosed(-50, 50).boxed());
        spinnerLabel.setValueSafe(audioModel.chordVelocity);
        spinnerLabel.setMenuEnabled(false);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), "chord volume offset from master");
      }
      {
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.chordMean = myType);
        spinnerLabel.setStream(IntStream.range(-12, 12 + 1).boxed()); // .setStream(IntStream.rangeClosed(-12, 12).boxed());
        spinnerLabel.setValueSafe(audioModel.chordMean);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), "pitch mean of notes in chord");
      }
      // myJPanel.add(LayoutUtils.getSeparator());
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "dynamics symbols take effect";
        JToggleButton jToggleButton = LayoutUtils.getJToggleButton();
        jToggleButton.setIcon(ComponentFactory.getIcon("icon.pia.png"));
        jToggleButton.setText("Dynam.");
        jToggleButton.setToolTipText(toolTip);
        jToggleButton.setPreferredSize(new Dimension(firstLabelWidth, 28));
        jToggleButton.setSelected(audioModel.dynamics);
        jToggleButton.addActionListener(myActionEvent -> audioModel.dynamics = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
      {
        String toolTip = "master volume";
        SpinnerLabelOld<Dynamics> spinnerLabel = new SpinnerLabelOld<>(myType -> audioModel.master = myType);
        spinnerLabel.setArray(Dynamics.values());
        spinnerLabel.setValueSafe(audioModel.master);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(35, 28), toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
    }
    {
      JPanel jPanel = addPanel();
      {
        JLabel jLabel = ComponentFactory.getJLabel("Metron.", null, null, firstLabelWidth);
        jPanel.add(jLabel);
        {
          SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>( //
              myInteger -> audioModel.metronome = myInteger);
          spinnerLabel.addSpinnerListener( //
              myInteger -> // mySpinnerLabel.
              jLabel.setIcon(audioModel.metronome == 0 ? met0 : met1));
          spinnerLabel.setList(Arrays.asList(0, 1, 2, 3, 4)); // .setStream(IntStream.rangeClosed(0, 4).boxed());
          // mySpinnerLabel.
          jLabel.setIcon(audioModel.metronome == 0 ? met0 : met1);
          spinnerLabel.setValueSafe(audioModel.metronome);
          spinnerLabel.addToComponentReduced(jPanel, new Dimension(25, 28), "metronome depth");
        }
      }
    }
  }
}
