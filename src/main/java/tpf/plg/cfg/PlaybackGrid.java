// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.util.stream.IntStream;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.sonata.Dynamic;
import tpf.eng.mod.AdvAudioModel;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;

class PlaybackGrid extends PanelGrid {
  public static final ImageIcon met1 = ComponentFactory.getIcon("icon.met.png");
  public static final ImageIcon met0 = ComponentFactory.getIcon("icon.met_0.png");

  PlaybackGrid(ScoreModel scoreModel) {
    super(3);
    AdvAudioModel audioModel = scoreModel.audioModel;
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.createJLabel("Extra", "icon.mis.png", null, firstLabelWidth));
      {
        JToggleButton jToggleButton = ComponentFactory.createJToggleButtonSmall( //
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
        JToggleButton jToggleButton = ComponentFactory.createJToggleButtonSmall( //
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
        JToggleButton jToggleButton = ComponentFactory.createJToggleButtonSmall( //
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
      jPanel.add(ComponentFactory.createSeparator());
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(-50, 50).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.chordVelocity = myType);
        spinnerLabel.setValue(audioModel.chordVelocity);
        spinnerLabel.setMenuEnabled(false);
        spinnerLabel.addToComponent(jPanel, "chord volume offset from master");
      }
      {
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(60 - 12, 60 + 12).boxed().toList());
        spinnerLabel.addSpinnerListener(myType -> audioModel.chordMean = myType);
        spinnerLabel.setValue(audioModel.chordMean);
        spinnerLabel.addToComponent(jPanel, "pitch mean of notes in chord");
      }
      // myJPanel.add(LayoutUtils.getSeparator());
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "dynamics symbols take effect";
        JToggleButton jToggleButton = ComponentFactory.createJToggleButton();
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
        SpinnerLabel<Dynamic> spinnerLabel = SpinnerLabel.of(Dynamic.values());
        spinnerLabel.addSpinnerListener(myType -> audioModel.master = myType);
        spinnerLabel.setValue(audioModel.master);
        spinnerLabel.addToComponent(jPanel, toolTip);
      }
      jPanel.add(ComponentFactory.createSeparator());
    }
    {
      JPanel jPanel = addPanel();
      {
        JLabel jLabel = ComponentFactory.createJLabel("Metron.", null, null, firstLabelWidth);
        jPanel.add(jLabel);
        {
          SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4);
          spinnerLabel.addSpinnerListener(myInteger -> audioModel.metronome = myInteger);
          spinnerLabel.addSpinnerListener( //
              myInteger -> jLabel.setIcon(audioModel.metronome == 0 ? met0 : met1));
          jLabel.setIcon(audioModel.metronome == 0 ? met0 : met1);
          spinnerLabel.setValue(audioModel.metronome);
          spinnerLabel.addToComponent(jPanel, "metronome depth");
        }
      }
    }
  }
}
