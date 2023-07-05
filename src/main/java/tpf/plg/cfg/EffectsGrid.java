// code by jph
package tpf.plg.cfg;

import javax.swing.JPanel;
import javax.swing.JToggleButton;

import tpf.eng.mod.AudioModel;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;

public class EffectsGrid extends PanelGrid {
  public EffectsGrid(ScoreModel scoreModel) {
    super(1);
    AudioModel audioModel = scoreModel.audioModel;
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Chords", "icon.hrp.png", null, firstLabelWidth));
      {
        JToggleButton jToggleButton = LayoutUtils.getJToggleButtonSmall( //
            ComponentFactory.getIcon("icon.cgz.png"), "filter out chords that are dissonant with the respective notes");
        jToggleButton.setSelected(audioModel.chordFilter);
        jToggleButton.addActionListener(myActionEvent -> audioModel.chordFilter = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
      {
        JToggleButton jToggleButton = LayoutUtils.getJToggleButtonSmall( //
            ComponentFactory.getIcon("icon.spn.gif"), "play all notes pitch neutralized");
        jToggleButton.setSelected(audioModel.pitchNeutralized);
        jToggleButton.addActionListener(myActionEvent -> audioModel.pitchNeutralized = jToggleButton.isSelected());
        jPanel.add(jToggleButton);
      }
    }
  }
}
