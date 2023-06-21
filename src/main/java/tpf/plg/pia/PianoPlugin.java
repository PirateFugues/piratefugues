// code by jph
package tpf.plg.pia;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.Clef;
import eng.gui.ComponentFactory;
import tpf.eng.mod.VoiceModel;
import tpf.eng.sub.StackSubscriber;
import tpf.gui.row.FilterTowerRow;
import tpf.gui.row.StackHeaderRow;
import tpf.plg.StackPlugin;
import tpf.syn.Tower;
import tpf.syn.bld.PianoBuilder;
import tpf.syn.bld.PianoThread;
import tpf.syn.bld.StackBuilder;
import tpf.syn.bld.TowerEvent;

public class PianoPlugin extends StackPlugin {
  SpinnerLabel<Integer> spinnerDebth;
  JToggleButton jToggleButtonAuto = ComponentFactory.getJToggleButton("icon.car.png", "auto advance");
  JLabel jLabel = new JLabel();
  private StackSubscriber stackSubscriber = new StackSubscriber() {
    @Override
    public void beforeEmit() {
      // n.a.
    }

    @Override
    public void towerProgress(TowerEvent myTowerEvent) {
      // n.a.
    }

    @Override
    public void stackChanged(Stack<Tower> myStack) {
      if (0 < myStack.size()) {
        revalidate();
        ensureVisible(myStack.get(0).ticks_offset);
      }
    }
  };
  PianoThread pianoThread = null;

  @Override
  public StackBuilder getStackBuilder() {
    return scoreModel.pianoBuilder;
  }

  @Override
  public void designDetails(JToolBar jToolBar) {
    final PianoBuilder pianoBuilder = scoreModel.pianoBuilder;
    // ---
    spinnerDebth = SpinnerLabel.of(0, 1, 2, 3, 4);
    spinnerDebth.addSpinnerListener(value -> pianoBuilder.pianoSpice.nudepth = value);
    spinnerDebth.setValue(pianoBuilder.pianoSpice.nudepth);
    spinnerDebth.addToComponentReduced(jToolBar, new Dimension(25, 28), "depth of piano builder");
    // ---
    // myJToolBar.addSeparator();
    // ---
    jToggleButtonAuto.addActionListener(myActionEvent -> {
      if (jToggleButtonAuto.isSelected()) {
        pianoThread = new PianoThread(scoreModel) {
          @Override
          public void stoppedEvent() {
            jToggleButtonAuto.setSelected(false);
            updateStackButtons();
          }
        };
      } else {
        pianoThread.stop();
        pianoThread = null;
      }
    });
    jToolBar.add(jToggleButtonAuto);
    jToolBar.add(jLabel);
    // ---
    // for (VoiceModel myVoiceModel : myScoreModel.myVoiceModelList) {
    // addAbstractRow(new StackHeaderRow(myVoiceModel, myPianoBuilder));
    // addAbstractRow(new TowerRow(Arrays.asList(new VoiceModel[] { myVoiceModel })));
    // }
    for (Clef clef : Clef.values()) {
      List<VoiceModel> list = new ArrayList<>();
      for (VoiceModel voiceModel : scoreModel.voiceModelList)
        if (voiceModel.voice.clef.equals(clef))
          list.add(voiceModel);
      if (!list.isEmpty()) {
        for (VoiceModel voiceModel : list)
          addAbstractRow(new StackHeaderRow(voiceModel, getStackBuilder()));
        addAbstractRow(new FilterTowerRow(list, getStackBuilder()));
        // addAbstractRow(new TowerRow(myList));
      }
    }
    addAbstractRow(new PianoBuilderRow(pianoBuilder));
    getStackBuilder().stackSubscribers.add(stackSubscriber);
  }

  @Override
  public void updateStackButtons() {
    super.updateStackButtons();
    boolean myBoolean = !canControl() || !getStackBuilder().stack_isEmpty();
    jToggleButtonAuto.setEnabled(myBoolean);
    jLabel.setText("");
  }

  @Override
  public boolean canControl() {
    return !jToggleButtonAuto.isSelected();
  }
}
