// code by jph
package tpf.plg.inl;

import java.awt.Dimension;
import java.util.NavigableSet;

import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.tensor.img.Hue;
import eng.gui.ComponentFactory;
import tpf.eng.mod.VoiceModel;
import tpf.eng.sub.InlaySubscriber;
import tpf.plg.ConditionPlugin;
import tpf.plg.edt.FiguredBassRow;
import tpf.syn.Inlay;
import tpf.syn.bld.ConditionBuilder;
import tpf.syn.bld.InlayBuilder;
import tpf.syn.bld.InlayBuilderSubscriber;
import tpf.utl.fac.TorrentMatchers;

public class InlayPlugin extends ConditionPlugin {
  final JToggleButton jToggleButtonSearching = new JToggleButton(ComponentFactory.getIcon("icon.isc.png"));
  JLabel jLabel = ComponentFactory.getJLabel("0", "", "number to compute", 45);
  InlaySubscriber inlaySubscriber = new InlaySubscriber() {
    @Override
    public void inlayInstalled(Inlay inlay) {
      updateInlayButtons();
    }

    @Override
    public void inlayRemoved() {
      updateInlayButtons();
    }
  };
  InlayBuilderSubscriber inlayDetectionSubscriber = new InlayBuilderSubscriber() {
    @Override
    public void searchStatus(boolean changed, NavigableSet<Integer> navigableSet, Integer myTicks) {
      {
        double tic = System.nanoTime() * 1e-9 * 0.1;
        jLabel.setBackground(Hue.of(tic, .25, .75, 1));
        jLabel.setText("" + navigableSet.size());
      }
    }

    @Override
    public void detectedAt(int ticks, int voice) {
      // n.a.
    }

    @Override
    public void stateChanged(boolean searching) {
      jToggleButtonSearching.setSelected(searching);
      jLabel.setEnabled(searching);
    }
  };

  @Override
  public ConditionBuilder getConditionBuilder() {
    return scoreModel.inlayBuilder;
  }

  @Override
  protected void designOptions() {
    final InlayBuilder inlayBuilder = scoreModel.inlayBuilder;
    // ---
    {
      JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.evh.png", "event horizon restricted to past");
      jToggleButton.setSelected(inlayBuilder.anteOnly);
      jToggleButton.addActionListener(myActionEvent -> {
        inlayBuilder.anteOnly = jToggleButton.isSelected();
        inlayBuilder.resetAll();
      });
      jToolBar.add(jToggleButton);
    }
    {
      JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.cub.gif", "tonal when selected, otherwise chromatic");
      jToggleButton.setSelected(inlayBuilder.tonal);
      jToggleButton.addActionListener(myActionEvent -> {
        inlayBuilder.tonal = jToggleButton.isSelected();
        inlayBuilder.resetAll();
      });
      jToolBar.add(jToggleButton);
    }
    // myJToolBar.addSeparator();
    // ---
    {
      inlayDetectionSubscriber.stateChanged(inlayBuilder.isSearching());
      jToggleButtonSearching.addActionListener(myActionEvent -> inlayBuilder.setSearching(jToggleButtonSearching.isSelected()));
      jToggleButtonSearching.setToolTipText("enable/disable inlay search task");
      jToolBar.add(jToggleButtonSearching);
    }
    // {
    // final JButton myJButton = new JButton(ComponentFactory.getIcon("icon.and.png"));
    // myJButton.addActionListener(myActionEvent -> {
    // myInlayBuilder.queue(getTicksRange(), myScoreModel.mySnapshot, myScoreModel.myRepertoire);
    // myScoreModel.requestTickedRepaint();
    // });
    // myJButton.setToolTipText("reset search results in view");
    // myJToolBar.add(myJButton);
    // }
    {
      jLabel.setHorizontalAlignment(SwingConstants.CENTER);
      jLabel.setOpaque(true);
      jToolBar.add(jLabel);
    }
    jToolBar.addSeparator();
    // ---
    // {
    // final JToggleButton myJToggleButton = new JToggleButton(ComponentFactory.getIcon("icon.lay.png"));
    // myJToggleButton.setSelected(myInlayBuilder.stackedDisplay);
    // myJToggleButton.addActionListener(myActionEvent -> {
    // myInlayBuilder.stackedDisplay = myJToggleButton.isSelected();
    // myScoreModel.requestTickedRepaint();
    // });
    // myJToggleButton.setToolTipText("stacked display");
    // myJToolBar.add(myJToggleButton);
    // }
    {
      // "melody search type"
      SpinnerLabel<TorrentMatchers> spinnerLabel = SpinnerLabel.of(TorrentMatchers.values());
      spinnerLabel.addSpinnerListener(myTorrentMatchers -> scoreModel.torrentMatchers = myTorrentMatchers);
      spinnerLabel.addSpinnerListener(myTorrentMatchers -> spinnerLabel.setToolTipText(myTorrentMatchers.myToolTip));
      spinnerLabel.setValue(scoreModel.torrentMatchers);
      spinnerLabel.addToComponentReduced(jToolBar, new Dimension(50, 28), scoreModel.torrentMatchers.myToolTip);
    }
    // ---
    for (VoiceModel voiceModel : scoreModel.voiceModelList) {
      addAbstractRow(new InlayHeaderRow(voiceModel, this));
      addAbstractRow(new InlayRow(voiceModel, this));
    }
    {
      final int index = scoreModel.voiceModelList.size() - 1;
      addAbstractRow(new FiguredBassRow(scoreModel.voiceModelList.get(index)));
    }
    addAbstractRow(new InlayBuilderRow(scoreModel));
    // ---
    scoreModel.inlaySubscribers.add(inlaySubscriber);
    scoreModel.inlayBuilderSubscribers.add(inlayDetectionSubscriber);
  }

  void updateInlayButtons() {
    boolean myBoolean = canSwitch_protected();
    abstractFrame.setCanSwitchPlugin(myBoolean);
  }

  protected boolean canSwitch_protected() {
    boolean myBoolean = true;
    for (VoiceModel voiceModel : scoreModel.voiceModelList)
      myBoolean &= voiceModel.myInlayMap.isEmpty();
    return myBoolean;
  }
}
