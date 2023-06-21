// code by jph
package tpf.plg.mus;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.LinkedList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import sys.gui.ComponentFactory;
import sys.mat.IntRange;
import tpf.cfg.GlobalSwitch;
import tpf.dep.SpinnerLabelOld;
import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.gui.win.PirateBar;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;
import tpf.plg.Plugin;
import tpf.prj.ProjectionAttributes;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.ConditionerReport;
import tpf.prj.bas.MomentumBase;
import tpf.prj.bas.TrackingBase;
import tpf.syn.mnt.MomentumReport;
import tpf.syn.trc.TrackingReport;

class ConditionerGrid extends PanelGrid {
  static final int extendedLabelWidth = firstLabelWidth + 12;
  static final Dimension myDimension = new Dimension(28, 28);

  ConditionerGrid(ScoreModel scoreModel) {
    super(8);
    final ProjectionAttributes projectionAttributes = scoreModel.projectionAttributes;
    // {
    // JPanel myJPanel = addPanel();
    // {
    // String myToolTip = "order0mod";
    // myJPanel.add(ComponentFactory.getJLabel("Order0Mod", "condition/icon.order0mod.png", myToolTip, extendedLabelWidth));
    // }
    // }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "order0raw";
        jPanel.add(ComponentFactory.getJLabel("Order0Raw", "condition/icon.Order0Raw.png", toolTip, extendedLabelWidth));
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "order1div";
        jPanel.add(ComponentFactory.getJLabel("Order1Div", "condition/icon.Order1Div.png", toolTip, extendedLabelWidth));
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "number of subsequent notes in a voice to be checked for consistency";
        jPanel.add(ComponentFactory.getJLabel("Tracking", "condition/icon.Tracking.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>();
        spinnerLabel.setList(TrackingBase.valid_rangeL);
        spinnerLabel.addSpinnerListener(myType -> {
          projectionAttributes.tracking_maxlength = myType;
          scoreModel.fireChangeSingle(Condition.Tracking);
        });
        spinnerLabel.setValueSafe(projectionAttributes.tracking_maxlength);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponentReduced(jPanel, myDimension, toolTip);
        // ---
        jPanel.add(LayoutUtils.getSeparator());
        JButton jButton = LayoutUtils.getJButton(ComponentFactory.getIcon("format/icon.html.png"));
        jButton.setToolTipText("export tracking statistics to html");
        jButton.addActionListener(myActionEvent -> GlobalSwitch.open( //
            new TrackingReport(Conditioner.getInstance().getTrackingBase()).asHtml()));
        jPanel.add(jButton);
        // ---
        scoreModel.conditionerSubscribers.add(new ConditionerSubscriber() {
          @Override
          public void onStarted() {
            jButton.setEnabled(false);
          }

          @Override
          public void onLoaded(Conditioner conditioner) {
            jButton.setEnabled(!conditioner.isEmpty());
          }
        });
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "number of subsequent chords to be checked for consistency";
        jPanel.add(ComponentFactory.getJLabel("Momentum", "condition/icon.Momentum.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>();
        spinnerLabel.addSpinnerListener(myType -> MomentumBase.max_sequence_length = myType);
        spinnerLabel.setList(Arrays.asList(3, 4)); // .setStream(IntStream.rangeClosed(3, 4).boxed());
        spinnerLabel.setValueSafe(MomentumBase.max_sequence_length);
        spinnerLabel.addToComponentReduced(jPanel, myDimension, toolTip);
        // ---
        jPanel.add(LayoutUtils.getSeparator());
        JButton jButton = LayoutUtils.getJButton(ComponentFactory.getIcon("format/icon.html.png"));
        jButton.setToolTipText("export momentum statistics to html");
        jButton.addActionListener(myActionEvent -> GlobalSwitch.open(new MomentumReport(Conditioner.getInstance().getMomentumBase().myBaseMap).asHtml()));
        jPanel.add(jButton);
        // ---
        scoreModel.conditionerSubscribers.add(new ConditionerSubscriber() {
          @Override
          public void onStarted() {
            spinnerLabel.setEnabled(false);
            jButton.setEnabled(false);
          }

          @Override
          public void onLoaded(Conditioner conditioner) {
            spinnerLabel.setEnabled(conditioner.isEmpty());
            jButton.setEnabled(!conditioner.isEmpty());
          }
        });
      }
      // {
      // JButton myJButton = LayoutUtils.getJButton("format/icon.html.png");
      // myJButton.setToolTipText("export tangents to html");
      // myJButton.addActionListener(myActionEvent -> new TangentsReport(Conditioner.getInstance().myTangentsBundle).toHtml());
      // myJPanel.add(myJButton);
      // }
      // myJPanel.add(LayoutUtils.getSeparator());
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "voice crossing threshold";
        jPanel.add(ComponentFactory.getJLabel("Crossing", "condition/icon.Crossing.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>();
        spinnerLabel.addSpinnerListener(myType -> {
          projectionAttributes.crossing_threshold = myType;
          // TODO need to recompute score projection!
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setList(Arrays.asList(0, 1, 2, 3, 4)); // .setStream(IntStream.rangeClosed(0, 4).boxed());
        spinnerLabel.setValueSafe(projectionAttributes.crossing_threshold);
        spinnerLabel.addToComponentReduced(jPanel, myDimension, toolTip);
      }
      jPanel.add(LayoutUtils.getSeparator());
      final JLabel jLabelPartition = new JLabel();
      jLabelPartition.setForeground(Color.gray);
      // ---
      final int voices = scoreModel.myScore.voices();
      for (int voice : new IntRange(voices)) {
        if (0 < voice) {
          final int index = voice;
          JToggleButton jToggleButton = LayoutUtils.getJToggleButton();
          jToggleButton.setSelected(projectionAttributes.bitSet.get(index));
          jToggleButton.setHorizontalAlignment(SwingConstants.CENTER);
          jToggleButton.setBorderPainted(false);
          jToggleButton.setText(getSeparator(jToggleButton.isSelected()));
          jToggleButton.setPreferredSize(new Dimension(16, 28));
          jToggleButton.addActionListener(myActionEvent -> {
            projectionAttributes.bitSet.set(index, jToggleButton.isSelected());
            jToggleButton.setText(getSeparator(jToggleButton.isSelected()));
            jLabelPartition.setText("" + projectionAttributes.getVoicePartition(voices));
            // for (int test : new IntRange(voices))
            // System.out.println(test + " " + myProjectionAttributes.getVoiceRange(test, voices));
            // myScoreModel.requestTickedRepaint();
            scoreModel.fireChange(0, scoreModel.myScore.ticks());
          });
          jPanel.add(jToggleButton);
        }
        // ---
        JLabel jLabel = new JLabel("" + voice);
        jLabel.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel.setPreferredSize(new Dimension(16, 28));
        jLabel.setOpaque(true);
        jPanel.add(jLabel);
        jLabelPartition.setText("" + projectionAttributes.getVoicePartition(voices)); // redundant
      }
      jPanel.add(LayoutUtils.getSeparator());
      jPanel.add(jLabelPartition);
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "voice hovering threshold";
        jPanel.add(ComponentFactory.getJLabel("Hovering", "condition/icon.Hovering.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>();
        spinnerLabel.addSpinnerListener(myType -> {
          projectionAttributes.hovering_threshold = myType;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setList(Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7)); // .setStream(IntStream.rangeClosed(0, 7).boxed());
        spinnerLabel.setValueSafe(projectionAttributes.hovering_threshold);
        spinnerLabel.addToComponentReduced(jPanel, myDimension, toolTip);
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "assumed span of hand of piano player";
        jPanel.add(ComponentFactory.getJLabel("Handling", "condition/icon.Handling.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabelOld<Integer> spinnerLabel = new SpinnerLabelOld<>();
        spinnerLabel.addSpinnerListener(type -> {
          projectionAttributes.handling_threshold = type;
          // myScoreModel.requestTickedRepaint();
        });
        spinnerLabel.setList(Arrays.asList(9, 10, 11, 12, 13, 14, 15, 16)); // .setStream(IntStream.rangeClosed(9, 16).boxed());
        spinnerLabel.setValueSafe(projectionAttributes.handling_threshold);
        spinnerLabel.addToComponentReduced(jPanel, myDimension, toolTip);
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        final String toolTip = "compile conditioner database";
        JToggleButton jToggleButton = LayoutUtils.getJToggleButton();
        jToggleButton.setIcon(ComponentFactory.getIcon("icon.plc.png"));
        jToggleButton.setText("Compile");
        jToggleButton.setToolTipText(toolTip);
        jToggleButton.setPreferredSize(new Dimension(extendedLabelWidth + 1 + myDimension.width, 28)); // vgap=1
        // myJToggleButton.setSelected(myAudioModel.dynamics);
        jToggleButton.addActionListener(new ActionListener() {
          @Override
          public void actionPerformed(ActionEvent myActionEvent) {
            // System.out.println("actionPerformed");
            if (jToggleButton.isSelected()) {
              scoreModel.runConditionerBuild(scoreModel.musedataSet);
              if (scoreModel.musedataSet.isEmpty()) {
                scoreModel.frameGroup.ensureVisible(Plugin.Musedata);
                // JOptionPane.showMessageDialog(null, //
                // "Please select scores\n\u3000from the database.", //
                // "Empty Selection", JOptionPane.INFORMATION_MESSAGE);
              }
            } else {
              scoreModel.runConditionerBuild(new LinkedList<>());
            }
          }
        });
        jPanel.add(jToggleButton);
        jPanel.add(LayoutUtils.getSeparator());
        // ---
        JButton jButton = LayoutUtils.getJButton("format/icon.html.png");
        jButton.setToolTipText("export conditioner statistics to html");
        jButton.addActionListener(myActionEvent -> GlobalSwitch.open(new ConditionerReport(Conditioner.getInstance()).asHtml()));
        jPanel.add(jButton);
        jPanel.add(LayoutUtils.getSeparator());
        // ---
        PirateBar pirateBar = new PirateBar();
        scoreModel.musedataVisitors.add(pirateBar.createMusedataVisitor());
        jPanel.add(pirateBar.jPanel);
        // ---
        scoreModel.conditionerSubscribers.add(new ConditionerSubscriber() {
          @Override
          public void onStarted() {
            jToggleButton.setText("loading");
            jToggleButton.setEnabled(false);
            jButton.setEnabled(false);
          }

          @Override
          public void onLoaded(Conditioner conditioner) {
            // myJToggleButton.setText("(loading)");
            jToggleButton.setSelected(!conditioner.isEmpty());
            if (conditioner.isEmpty()) {
              jToggleButton.setIcon(ComponentFactory.getIcon("icon.plc.png"));
              jToggleButton.setText("Compile");
              jToggleButton.setToolTipText(toolTip);
            } else {
              jToggleButton.setIcon(ComponentFactory.getIcon("icon.skl.png"));
              jToggleButton.setText("Unload " + conditioner.size());
              jToggleButton.setToolTipText("unload conditioner database");
            }
            jToggleButton.setEnabled(true);
            jButton.setEnabled(!conditioner.isEmpty());
          }
        });
      }
    }
  }

  private static String getSeparator(boolean isSelected) {
    return isSelected ? "|" : "";
  }
}
