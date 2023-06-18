// code by jph
package tpf.plg;

import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

import javax.swing.JButton;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import ch.alpine.bridge.swing.SpinnerLabel;
import sys.gui.ComponentFactory;
import tpf.eng.sub.StackSubscriber;
import tpf.syn.Tower;
import tpf.syn.bld.ConditionBuilder;
import tpf.syn.bld.StackBuilder;
import tpf.syn.bld.TowerEvent;

public abstract class StackPlugin extends ConditionPlugin {
  JButton jButtonStop = new JButton(ComponentFactory.getIcon("icon.sto.gif"));
  JButton jButtonBack = new JButton(ComponentFactory.getIcon("icon.arb.png"));
  JButton jButtonRemv = new JButton(ComponentFactory.ICON_TRASH);
  JButton jButtonView = new JButton(ComponentFactory.getIcon("icon.eye.jpg"));
  JButton jButtonStep = new JButton(ComponentFactory.getIcon("icon.ari.gif"));
  private boolean canControl = true;
  private StackSubscriber stackSubscriber = new StackSubscriber() {
    @Override
    public void beforeEmit() {
      // n.a.
    }

    @Override
    public void towerProgress(TowerEvent towerEvent) {
      canControl = false;
      updateStackButtons();
    }

    @Override
    public void stackChanged(Stack<Tower> stack) {
      canControl = true;
      updateStackButtons();
    }
  };

  public boolean canControl() {
    return canControl;
  }

  @Override
  public ConditionBuilder getConditionBuilder() {
    return getStackBuilder();
  }

  public abstract StackBuilder getStackBuilder();

  @Override
  protected final void designOptions() {
    getStackBuilder().stackSubscribers.add(stackSubscriber);
    // ---
    {
      List<Integer> list = Arrays.asList(1000, 2000, 4000, 8000, 16000, 32000);
      SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(list);
      spinnerLabel.addSpinnerListener(myInteger -> getStackBuilder().abort_on = myInteger);
      spinnerLabel.setValue(getStackBuilder().abort_on);
      spinnerLabel.addToComponentReduced(jToolBar, new Dimension(55, 28), "threshold");
    }
    {
      final JToggleButton jToggleButton = new JToggleButton(ComponentFactory.getIcon("icon.cls.gif"));
      jToggleButton.setPreferredSize(dimension);
      jToggleButton.setToolTipText("glue low");
      jToggleButton.setSelected(getStackBuilder().insert_lo);
      jToggleButton.addActionListener(myActionEvent -> getStackBuilder().insert_lo = jToggleButton.isSelected());
      jToolBar.add(jToggleButton);
    }
    {
      final JToggleButton jToggleButton = new JToggleButton(ComponentFactory.getIcon("icon.glu.png"));
      jToggleButton.setPreferredSize(dimension);
      jToggleButton.setToolTipText("glue high");
      jToggleButton.setSelected(getStackBuilder().glue_hi);
      jToggleButton.addActionListener(myActionEvent -> getStackBuilder().glue_hi = jToggleButton.isSelected());
      jToolBar.add(jToggleButton);
    }
    jToolBar.addSeparator();
    // ---
    {
      jButtonStop.addActionListener(actionEvent -> jButtonStop.setEnabled(getStackBuilder().cancel()));
      jButtonStop.setPreferredSize(dimension);
      jButtonStop.setToolTipText("stop computation [ctrl+c]");
      jToolBar.add(jButtonStop);
    }
    // ---
    {
      jButtonBack.addActionListener(actionEvent -> getStackBuilder().stepBack());
      jButtonBack.setPreferredSize(dimension);
      jButtonBack.setToolTipText("step back");
      jToolBar.add(jButtonBack);
    }
    {
      jButtonRemv.addActionListener(myActionEvent -> {
        if (getStackBuilder().isComputing)
          getStackBuilder().continueComputing = false;
        else {
          boolean myBoolean = getStackBuilder().clearStack();
          if (!myBoolean)
            getStackBuilder().clearConfiguration();
        }
      });
      jButtonRemv.setPreferredSize(dimension);
      jButtonRemv.setToolTipText("remove");
      jToolBar.add(jButtonRemv);
    }
    {
      jButtonView.addActionListener(myActionEvent -> {
        Tower myTower = getStackBuilder().stack_peek();
        setViewAtTicks(myTower.ticks_offset);
      });
      jButtonView.setPreferredSize(dimension);
      jButtonView.setToolTipText("set view on stack");
      jToolBar.add(jButtonView);
    }
    {
      jButtonStep.addActionListener(myActionEvent -> getStackBuilder().advance());
      jButtonStep.setPreferredSize(dimension);
      jButtonStep.setToolTipText("advance");
      jToolBar.add(jButtonStep);
      jToolBar.addSeparator();
    }
    updateStackButtons();
    // ---
    designDetails(jToolBar);
  }

  public void updateStackButtons() {
    jButtonStop.setEnabled(getStackBuilder().isBusy());
    // ---
    {
      boolean myBoolean = canControl() && !getStackBuilder().stack_isEmpty();
      jButtonBack.setEnabled(myBoolean);
      jButtonRemv.setEnabled(myBoolean);
      jButtonView.setEnabled(myBoolean);
      jButtonStep.setEnabled(myBoolean);
      abstractFrame.setCanSwitchPlugin(canControl() && getStackBuilder().stack_isEmpty());
    }
  }

  public abstract void designDetails(JToolBar myJToolBar);
}
