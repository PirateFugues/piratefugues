// code by jph
package tpf.plg.mus;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import sys.mat.IntRange;
import tpf.cfg.GlobalSwitch;
import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.gui.ComponentFactory;
import tpf.gui.win.PirateBar;
import tpf.plg.PanelGrid;
import tpf.plg.Plugin;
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
        jPanel.add(ComponentFactory.createJLabel("Order0Raw", "condition/icon.Order0Raw.png", toolTip, extendedLabelWidth));
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "order1div";
        jPanel.add(ComponentFactory.createJLabel("Order1Div", "condition/icon.Order1Div.png", toolTip, extendedLabelWidth));
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "number of subsequent notes in a voice to be checked for consistency";
        jPanel.add(ComponentFactory.createJLabel("Tracking", "condition/icon.Tracking.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(TrackingBase.valid_rangeL);
        spinnerLabel.addSpinnerListener(myType -> {
          projectionAttributes.tracking_maxlength = myType;
          scoreModel.fireChangeSingle(Condition.Tracking);
        });
        spinnerLabel.setValue(projectionAttributes.tracking_maxlength);
        spinnerLabel.setMenuHover(true);
        spinnerLabel.addToComponent(jPanel, toolTip);
        // ---
        jPanel.add(ComponentFactory.createSeparator());
        JButton jButton = ComponentFactory.getJButton(ComponentFactory.getIcon("format/icon.html.png"));
        jButton.setToolTipText("export tracking statistics to html");
        jButton.addActionListener(myActionEvent -> {
          try {
            GlobalSwitch.open( //
                new TrackingReport(Conditioner.getInstance().getTrackingBase()).asHtml());
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        });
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
        jPanel.add(ComponentFactory.createJLabel("Momentum", "condition/icon.Momentum.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(3, 4);
        spinnerLabel.addSpinnerListener(myType -> MomentumBase.max_sequence_length = myType);
        spinnerLabel.setValue(MomentumBase.max_sequence_length);
        spinnerLabel.addToComponent(jPanel, toolTip);
        // ---
        jPanel.add(ComponentFactory.createSeparator());
        JButton jButton = ComponentFactory.getJButton(ComponentFactory.getIcon("format/icon.html.png"));
        jButton.setToolTipText("export momentum statistics to html");
        jButton.addActionListener(myActionEvent -> {
          try {
            GlobalSwitch.open(new MomentumReport(Conditioner.getInstance().getMomentumBase().myBaseMap).asHtml());
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        });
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
        jPanel.add(ComponentFactory.createJLabel("Crossing", "condition/icon.Crossing.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4);
        spinnerLabel.addSpinnerListener(myType -> {
          projectionAttributes.crossing_threshold = myType;
          // TODO TPF need to recompute score projection!
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(projectionAttributes.crossing_threshold);
        spinnerLabel.addToComponent(jPanel, toolTip);
      }
      jPanel.add(ComponentFactory.createSeparator());
      final JLabel jLabelPartition = new JLabel();
      jLabelPartition.setForeground(Color.gray);
      // ---
      final int voices = scoreModel.myScore.voices();
      for (int voice : IntRange.positive(voices)) {
        if (0 < voice) {
          final int index = voice;
          JToggleButton jToggleButton = ComponentFactory.createJToggleButton();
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
      jPanel.add(ComponentFactory.createSeparator());
      jPanel.add(jLabelPartition);
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "voice hovering threshold";
        jPanel.add(ComponentFactory.createJLabel("Hovering", "condition/icon.Hovering.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(0, 1, 2, 3, 4, 5, 6, 7);
        spinnerLabel.addSpinnerListener(myType -> {
          projectionAttributes.hovering_threshold = myType;
          scoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(projectionAttributes.hovering_threshold);
        spinnerLabel.addToComponent(jPanel, toolTip);
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        String toolTip = "assumed span of hand of piano player";
        jPanel.add(ComponentFactory.createJLabel("Handling", "condition/icon.Handling.png", toolTip, extendedLabelWidth));
        // ---
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(9, 10, 11, 12, 13, 14, 15, 16);
        spinnerLabel.addSpinnerListener(type -> {
          projectionAttributes.handling_threshold = type;
          // myScoreModel.requestTickedRepaint();
        });
        spinnerLabel.setValue(projectionAttributes.handling_threshold);
        spinnerLabel.addToComponent(jPanel, toolTip);
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        final String toolTip = "compile conditioner database";
        JToggleButton jToggleButton = ComponentFactory.createJToggleButton();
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
        jPanel.add(ComponentFactory.createSeparator());
        // ---
        JButton jButton = ComponentFactory.createJButton("format/icon.html.png");
        jButton.setToolTipText("export conditioner statistics to html");
        jButton.addActionListener(_ -> {
          try {
            GlobalSwitch.open(new ConditionerReport(Conditioner.getInstance()).asHtml());
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        });
        jPanel.add(jButton);
        jPanel.add(ComponentFactory.createSeparator());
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
