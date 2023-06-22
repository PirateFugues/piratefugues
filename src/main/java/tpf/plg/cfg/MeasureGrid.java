// code by jph
package tpf.plg.cfg;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.Division;
import eng.Divisions;
import eng.Meter;
import eng.Metric;
import eng.gui.ComponentFactory;
import tpf.dep.Score;
import tpf.dep.SpinnerLabelOld;
import tpf.eng.mod.ScoreModel;
import tpf.plg.LayoutUtils;
import tpf.plg.PanelGrid;
import tpf.utl.Timescale;
import tpf.utl.TimescalePacker;

class MeasureGrid extends PanelGrid {
  SpinnerLabel<Integer> spinnerQuarter = SpinnerLabel.of(Metric.quartersList);
  SpinnerLabel<Integer> spinnerMeasure = SpinnerLabel.of(Metric.measuresList);
  final List<String> allDivisionsString = new ArrayList<>(); // filled based on measure
  List<Division> allDivisions; // filled based on measure
  SpinnerLabelOld<String> spinnerDivision = new SpinnerLabelOld<>();
  // ---
  final JLabel jLabelMeter = new JLabel("", SwingConstants.CENTER);
  final JLabel jLabelDivision = new JLabel();

  MeasureGrid(ScoreModel scoreModel) {
    super(2);
    this.scoreModel = scoreModel;
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Metrics", "icon.unc.gif", "quarter, measure, and division", firstLabelWidth));
      // ---
      spinnerQuarter.addSpinnerListener(type -> {
        scoreModel.myScore.quarter = type;
        scoreModel.notifyMeasureSubscribers();
        scoreModel.fireChange(0, 0);
      });
      // spinnerQuarter.setList();
      spinnerQuarter.addToComponentReduced(jPanel, new Dimension(25, 28), "ticks of quarter");
      // ---
      spinnerMeasure.addSpinnerListener(type -> {
        recomputeDivision(type);
        scoreModel.notifyMeasureSubscribers();
        scoreModel.fireChange(0, 0);
      });
      spinnerMeasure.addToComponentReduced(jPanel, new Dimension(25, 28), "ticks of measure");
      // ---
      final JPanel rows = new JPanel(new GridLayout(2, 1));
      spinnerDivision.addSpinnerListener(myType -> {
        scoreModel.myScore.division = allDivisions.get(spinnerDivision.getIndex());
        scoreModel.notifyMeasureSubscribers();
        scoreModel.fireChange(0, 0);
      });
      spinnerDivision.setList(allDivisionsString);
      recomputeDivision(scoreModel.myScore.measure());
      spinnerDivision.getLabelComponent().addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent mouseEvent) {
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON2:
            StringSelection stringSelection = new StringSelection(spinnerDivision.getLabelComponent().getText());
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
            break;
          }
        }
      });
      spinnerDivision.addToComponentReduced(rows, new Dimension(120, 14), "factors of division");
      jLabelDivision.setPreferredSize(spinnerDivision.getLabelComponent().getPreferredSize());
      rows.add(jLabelDivision);
      jPanel.add(rows);
      jPanel.add(spinnerDivision.getSpinnerComponent());
      // ---
      jLabelMeter.setOpaque(true);
      jLabelMeter.setToolTipText("meter (derived from quarter and division)");
      jLabelMeter.setPreferredSize(new Dimension(45, 28)); // 50
      jPanel.add(jLabelMeter);
      // ---
      scoreModel.measureSubscribers.add(() -> updateLabels());
      scoreModel.metaSubscribers.add(myScore -> {
        spinnerQuarter.setValue(myScore.quarter);
        spinnerMeasure.setValue(myScore.measure());
        recomputeDivision(scoreModel.myScore.measure());
      });
    }
    {
      JPanel jPanel = addPanel();
      jPanel.add(ComponentFactory.getJLabel("Append", "icon.bon.png", "number of measures to append", firstLabelWidth));
      {
        // calls setZoom probably because of scroll bar
        SpinnerLabel<Integer> spinnerLabel = SpinnerLabel.of(IntStream.rangeClosed(0, 10).boxed().toList());
        spinnerLabel.addSpinnerListener(myInteger -> {
          scoreModel.setBlank(myInteger);
          abstractPlugin.abstractFrame.setZoom(abstractPlugin.abstractFrame.zoom);
        });
        // setStream(IntStream.rangeClosed(0, 10).boxed()); // also relevant for offscreen rendering
        // spinnerLabel.setStream();
        spinnerLabel.setValue(scoreModel.displayConfiguration.blank);
        // mySpinnerLabel.myJLabel.setIcon(ComponentFactory.getIcon("icon.bon.png"));
        // mySpinnerLabel.myJLabel.setHorizontalAlignment(SwingConstants.CENTER);
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(25, 28), "append measures");
      }
      jPanel.add(LayoutUtils.getSeparator());
      for (int factor : new Integer[] { 2, 3 }) {
        JButton jButton = LayoutUtils.getJButton("icon.x" + factor + ".png");
        int final_factor = factor;
        jButton.addActionListener(actionEvent -> {
          if (Timescale.canStretch(scoreModel.myScore, final_factor)) {
            Timescale.stretch(scoreModel.myScore, final_factor);
            recomputeDivision(scoreModel.myScore.measure());
            scoreModel.notifyMeasureSubscribers();
            scoreModel.fireChange(0, scoreModel.myScore.ticks());
          }
        });
        jPanel.add(jButton);
      }
      jPanel.add(LayoutUtils.getSeparator());
      {
        JButton jButton = LayoutUtils.getJButton("icon.zip.gif");
        jButton.addActionListener(myActionEvent -> packAction());
        jPanel.add(jButton);
      }
      // myJPanel.add(LayoutUtils.getSeparator());
      // {
      // JToggleButton myJToggleButton = ComponentFactory.getJToggleButton("icon.1.gif", "traditional measure counter");
      // myJToggleButton.setPreferredSize(new Dimension(28, 28));
      // myJToggleButton.setFocusable(false);
      // myJToggleButton.setSelected(myScoreModel.myDisplayConfiguration.traditionalMeasureCounter);
      // myJToggleButton.addActionListener(myActionEvent -> {
      // myScoreModel.myDisplayConfiguration.traditionalMeasureCounter = myJToggleButton.isSelected();
      // myScoreModel.myPlaybackScheduler.mySubscriberList.forEach(AudioSubscriber::selectionChanged);
      // });
      // myJPanel.add(myJToggleButton);
      // }
    }
    updateLabels();
  }

  private void packAction() {
    TimescalePacker timescalePacker = new TimescalePacker(scoreModel.myScore, true);
    if (timescalePacker.canPack()) {
      timescalePacker.pack();
      recomputeDivision(scoreModel.myScore.measure());
      scoreModel.notifyMeasureSubscribers();
      scoreModel.fireChange(0, scoreModel.myScore.ticks());
    } else {
      int ticks = timescalePacker.ticks;
      if (0 <= ticks) {
        scoreModel.audioModel.setSelectionEnd(ticks);
        scoreModel.frameGroup.requestTicksVisible(ticks);
      }
      scoreModel.displayConfiguration.flashString("pack impossible: " + timescalePacker.myString);
    }
  }

  private void recomputeDivision(int measure) {
    allDivisions = Divisions.all(measure);
    allDivisionsString.clear();
    for (Division division : allDivisions)
      allDivisionsString.add(Division.toPlainString(division.getFactorList()));
    int index = allDivisions.indexOf(scoreModel.myScore.division);
    if (index < 0) {
      index = 0; // this choice is arbitrary
      scoreModel.myScore.division = allDivisions.get(index);
    }
    spinnerDivision.setIndex(index);
  }

  private void updateLabels() {
    Score score = scoreModel.myScore;
    spinnerQuarter.setValue(score.quarter);
    spinnerMeasure.setValue(score.measure());
    Meter meter = score.getMeter();
    jLabelMeter.setText(meter.toString());
    // jLabelMeter.setBackground(meter.isValid() ? null : Color.red);
    jLabelDivision.setText(Division.toPlainString(score.division.getList()));
  }
}
