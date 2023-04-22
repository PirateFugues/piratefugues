// code by jph
package tpf.plg.fug;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collections;

import javax.swing.JButton;
import javax.swing.JToolBar;

import sys.gui.ComponentFactory;
import tpf.eng.mod.VoiceModel;
import tpf.plg.StackPlugin;
import tpf.syn.bld.StackBuilder;

public class FugalPlugin extends StackPlugin {
  @Override
  public StackBuilder getStackBuilder() {
    return scoreModel.fugalBuilder;
  }

  @Override
  public void designDetails(JToolBar jToolBar) {
    {
      JButton jButton = new JButton(ComponentFactory.getIcon("icon.srm.png"));
      jButton.setToolTipText("remove all seeds");
      jButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent actionEvent) {
          scoreModel.fugalBuilder.seedSet.clear();
          scoreModel.requestTickedRepaint();
        }
      });
      jToolBar.add(jButton);
    }
    // ---
    for (VoiceModel voiceModel : scoreModel.voiceModelList) {
      addAbstractRow(new FugalHeaderRow(voiceModel, scoreModel.fugalBuilder));
      addAbstractRow(new FugalRow(Collections.singletonList(voiceModel), getStackBuilder()));
    }
    addAbstractRow(new FugalBuilderRow(scoreModel.fugalBuilder));
  }
}
