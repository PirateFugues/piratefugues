// code by jph
package tpf.plg.cmp;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.hrm.ChordLookup;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.tri.Triad;
import tpf.dat.cad.CadenceResultSet;
import tpf.eng.sub.TowerSubscriber;
import tpf.gui.ComponentFactory;
import tpf.plg.PanelGrid;
import tpf.plg.Plugin;
import tpf.prj.cmp.RatingResult;
import tpf.syn.Tower;

public class RatingSummaryRow extends PanelGrid {
  private JButton jButtonBest;
  private JButton jButtonFull;
  private JButton jButtonNext;
  private JButton jButtonTriad;
  private final JLabel jLabelTime = new JLabel();
  private Tower tower;
  // ---
  final TowerSubscriber towerSubscriber = new TowerSubscriber() {
    @Override
    public void installedTower(Tower tower_) {
      // TODO TPF this is also called when rating is changed!!!
      // System.out.println("install tower");
      tower = tower_;
      // ---
      long sum = tower.ratingMap.values().stream().mapToLong(myRatingResult -> myRatingResult.myLong).sum();
      jLabelTime.setText(String.format("%7.3f s", sum * 0.001)); // + " ms"
      // ---
      updateToolbar();
    }

    @Override
    public void deinstalledTower() {
      // System.out.println(" --- DEinstall tower");
      tower = null;
      updateToolbar();
      // myScoreModel.myFrameGroup.pop(Plugin.Rating);
      jLabelTime.setText("");
    }
  };
  // ---
  Color color = Color.gray;

  public RatingSummaryRow() {
    super(1);
    // ---
    {
      // JLabel myJLabel = new JLabel("");
      // myJLabel.setForeground(myColor);
      // myJPanel.add(myJLabel);
    }
    // ---
    {
      JPanel jPanel = addPanel();
      // ---
      jButtonFull = ComponentFactory.createJButton("icon.cka.png"); // new JButton(ComponentFactory.getIcon("icon.cka.png"))
      jButtonFull.setToolTipText("select all");
      jButtonFull.addActionListener(myActionEvent -> {
        for (RatingResult ratingResult : tower.ratingMap.values()) {
          ratingResult.selection_beg = 0;
          ratingResult.selection_end = ratingResult.length;
        }
        tower.cadenceFilter = null;
        tower.ratingChanged();
      });
      jPanel.add(jButtonFull);
      // ---
      jButtonNext = ComponentFactory.createJButton("icon.drl.png"); // new JButton(ComponentFactory.getIcon("icon.drl.png"))
      jButtonNext.setToolTipText("narrow down to selection");
      jButtonNext.addActionListener(actionEvent -> tower.stackBuilder.stack_push(tower.createFromFilter()));
      jPanel.add(jButtonNext);
      // ---
      jButtonBest = ComponentFactory.createJButton("icon.trp.png"); // new JButton(ComponentFactory.getIcon("icon.trp.png"))
      jButtonBest.setToolTipText("jump to weighted preference");
      jButtonBest.addActionListener(myActionEvent -> {
        tower.selected_index = scoreModel.selectorModel.getActiveSelector().getFavorite(tower);
        tower.ratingChanged();
      });
      jPanel.add(jButtonBest);
      // ---
      jPanel.add(ComponentFactory.createSeparator());
      // ---
      {
        jButtonTriad = ComponentFactory.createJButton("icon.tri.png");
        jButtonTriad.setToolTipText("filter by cadence");
        jButtonTriad.addActionListener(new ActionListener() {
          @Override
          public void actionPerformed(ActionEvent actionEvent) {
            CadenceResultSet cadenceResultSet = new CadenceResultSet();
            {
              ChordLookup chordLookup = new ChordLookup(Theory.uniform);
              for (ScoreArray scoreArray : tower.myFilter) {
                List<Triad> list = chordLookup.getTriadMap(scoreArray, false).values().stream().collect(Collectors.toList());
                cadenceResultSet.add(list);
              }
            }
            scoreModel.cadenceModel.updateSet(cadenceResultSet);
            abstractPlugin.abstractFrame.setPlugin(Plugin.Cadence);
          }
        });
        jPanel.add(jButtonTriad);
        // icon.cdu.png
      }
      {
        // JLabel myJLabel = ComponentFactory.getJLabel("effort", "icon.clc.png", "time to compute all tower ratings", firstLabelWidth);
        // myJLabel.setForeground(myColor);
        // myJPanel.add(myJLabel);
        // // ---
        // myJLabelTime.setForeground(myColor);
        // myJPanel.add(myJLabelTime);
      }
    }
    updateToolbar();
  }

  private void updateToolbar() {
    boolean hasTower = tower != null;
    boolean allSelected = hasTower ? tower.getFilterSize() == tower.getFinalListSize() : false;
    boolean nonEmpty = hasTower && !tower.myFilter.isEmpty();
    jButtonBest.setEnabled(hasTower && allSelected);
    jButtonFull.setEnabled(hasTower && !allSelected);
    jButtonNext.setEnabled(nonEmpty && !allSelected);
    jButtonTriad.setEnabled(nonEmpty);
  }
}
