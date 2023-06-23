// code by jpg
package tpf.plg.cmp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Map.Entry;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import eng.ScoreArray;
import eng.gui.ComponentFactory;
import sys.col.Colors;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.SelectorSubscriber;
import tpf.eng.sub.TowerSubscriber;
import tpf.gui.row.AbstractRow;
import tpf.prj.cmp.Rating;
import tpf.prj.cmp.RatingResult;
import tpf.syn.Tower;

public class RatingRow extends AbstractRow {
  private static final Color evalcurve = new Color(141, 28, 16, 192);
  public static final Color ratingShading = new Color(134, 196, 63);
  public static final Color positiveWeightColor = new Color(163, 184, 204);
  public static final Color negativeWeightColor = new Color(204, 163, 182);
  private static final String empty = " ";
  // ---
  private final Rating rating;
  final JLabel jLabelTime = new JLabel(empty, SwingConstants.RIGHT);
  final JLabel jLabelIndp = new JLabel(empty, SwingConstants.RIGHT);
  private Tower tower = null;
  private final Dimension dimension = new Dimension(1, 1);
  private final ScalarPanel scalarPanel;
  final JToggleButton jToggleButtonEna = new JToggleButton();
  final JToggleButton jToggleButtonInv = new JToggleButton();
  public final TowerSubscriber towerSubscriber = new TowerSubscriber() {
    @Override
    public void installedTower(Tower installed) {
      tower = installed;
      jComponent.repaint();
      jLabelTime.setText(tower.ratingMap.get(rating).myLong + ""); // + " ms"
      jLabelIndp.setText(String.format("%3d%%", Math.round(100 * tower.ratingCorrelation.independence(rating.ordinal()))));
    }

    @Override
    public void deinstalledTower() {
      tower = null;
      jComponent.setToolTipText(rating.string);
      jComponent.repaint();
      jLabelTime.setText(empty);
      jLabelIndp.setText(empty);
    }
  };
  public SelectorSubscriber selectorSubscriber = new SelectorSubscriber() {
    @Override
    public void weightsChanged() {
      double value = scoreModel.selectorModel.getActiveSelector().weights.get(rating);
      weightPositive = Math.abs(value);
      inverted = value < 0;
      updateWeightGui();
    }

    @Override
    public void humanSet(Rating rating, double myDouble) {
      // n.a.
    }
  };
  // ---
  double weightPositive;
  boolean inverted;

  void updateWeight() {
    scoreModel.selectorModel.getActiveSelector().setWeight(rating, inverted ? -weightPositive : weightPositive);
  }

  void updateWeightGui() {
    jToggleButtonInv.setSelected(inverted);
    scalarPanel.setValueFromExtern(weightPositive);
    scalarPanel.jProgressBar.setForeground(inverted ? negativeWeightColor : positiveWeightColor);
    scalarPanel.jProgressBar.setEnabled(scoreModel.selectorModel.getActiveSelector().canEditWeights());
    scalarPanel.jProgressBar.setToolTipText(rating.string);
  }

  public RatingRow(Rating rating, ScoreModel scoreModel) {
    this.rating = rating;
    this.scoreModel = scoreModel;
    double myDouble = scoreModel.selectorModel.getActiveSelector().weights.get(rating);
    weightPositive = Math.abs(myDouble);
    inverted = myDouble < 0;
    // ---
    scalarPanel = new ScalarPanel(weightPositive) {
      @Override
      public void setValueEvent(double myDouble) {
        weightPositive = myDouble;
        updateWeight();
      }
    };
    {
      JPanel myNorth = new JPanel(new BorderLayout());
      JPanel myGrid = new JPanel(new GridLayout(1, 2));
      {
        boolean isBlocked = scoreModel.ratingBlock.contains(rating);
        jToggleButtonEna.setToolTipText("enable/disable computation of rating");
        jToggleButtonEna.setSelected(isBlocked);
        jToggleButtonEna.setIcon(ComponentFactory.getIcon("icon.rc0.png"));
        jToggleButtonEna.setSelectedIcon(ComponentFactory.getIcon("icon.rc1.png"));
        jToggleButtonEna.setPreferredSize(new Dimension(16, 16));
        jToggleButtonEna.setBorderPainted(false);
        jToggleButtonEna.addActionListener(myActionEvent -> {
          if (jToggleButtonEna.isSelected())
            scoreModel.ratingBlock.add(rating);
          else
            scoreModel.ratingBlock.remove(rating);
        });
        myGrid.add("West", jToggleButtonEna);
      }
      if (rating.isInvertible) {
        jToggleButtonEna.setToolTipText("normal/inverted sorting of rating results");
        jToggleButtonInv.setSelected(inverted);
        jToggleButtonInv.setIcon(ComponentFactory.getIcon("icon.tup.gif"));
        jToggleButtonInv.setSelectedIcon(ComponentFactory.getIcon("icon.tdo.gif"));
        jToggleButtonInv.setPreferredSize(new Dimension(16, 16));
        jToggleButtonInv.setBorderPainted(false);
        jToggleButtonInv.addActionListener(new ActionListener() {
          @Override
          public void actionPerformed(ActionEvent actionEvent) {
            inverted = jToggleButtonInv.isSelected();
            updateWeight();
            updateWeightGui();
          }
        });
        myGrid.add(jToggleButtonInv);
      }
      myNorth.add("West", myGrid);
      jLabelTime.setToolTipText("computation time of rating [ms]");
      jLabelTime.setFont(new Font("Courier", Font.PLAIN, 11));
      jLabelTime.setForeground(Color.gray);
      jLabelTime.setPreferredSize(new Dimension(0, 16));
      myNorth.add("Center", jLabelTime);
      jPanel.add("North", myNorth);
    }
    // ---
    scalarPanel.jProgressBar.setPreferredSize(new Dimension(48, 20));
    jPanel.add("Center", scalarPanel.jProgressBar);
    // ---
    {
      JPanel mySouth = new JPanel(new BorderLayout());
      jLabelIndp.setFont(new Font("Courier", Font.PLAIN, 11));
      jLabelIndp.setForeground(Color.lightGray);
      jLabelIndp.setPreferredSize(new Dimension(0, 10));
      jLabelIndp.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent mouseEvent) {
          if (tower != null)
            JOptionPane.showMessageDialog(null, //
                tower.ratingCorrelation.getReport(rating.ordinal()), //
                "Correlation with " + rating, JOptionPane.INFORMATION_MESSAGE);
        }
      });
      mySouth.add("Center", jLabelIndp);
      jPanel.add("South", mySouth);
    }
    updateWeightGui();
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 32 + 10 + 4 * zoom;
  }

  @Override
  protected void render(Graphics2D graphics) {
    boolean hasResult = false; // for separator line
    dimension.setSize(jComponent_getSize());
    if (tower != null) {
      RatingResult ratingResult = tower.ratingMap.get(rating);
      if (0 < ratingResult.length) {
        final int length = dimension.width;
        int[] bucket_count = new int[length];
        int[] bucket_total = new int[length];
        for (int count : IntRange.positive(ratingResult.length)) {
          int cix = index2pixel(count);
          int myInt = ratingResult.mapIndex[count];
          if (tower.filtration[myInt])
            ++bucket_count[cix];
          ++bucket_total[cix];
        }
        for (int count : IntRange.positive(bucket_count.length)) {
          if (0 < bucket_total[count]) {
            int alpha = 0;
            if (0 < bucket_count[count])
              alpha = Math.max(32, bucket_count[count] * 196 / bucket_total[count]);
            graphics.setColor(Colors.withAlpha(ratingShading, alpha));
          }
          graphics.drawLine(count, 0, count, dimension.height); // drawLine has to be outside if clause
        }
        // ---
        if (!tower.myFilter.isEmpty()) {
          ScoreArray scoreArray = tower.getSelectedArray();
          if (ratingResult.mapOrdinal.containsKey(scoreArray)) {
            int selected_index = ratingResult.mapOrdinal.get(scoreArray);
            int cix = index2pixel(selected_index);
            graphics.setColor(Color.blue);
            graphics.drawRect(cix - 1, 0, 2, dimension.height - 1);
          }
        }
        // ---
        // BEGIN: thin separator line
        hasResult = true;
        graphics.setColor(separatorLineColor);
        graphics.drawLine(0, dimension.height - 1, dimension.width, dimension.height - 1);
        // END: thin separator line
        // BEGIN: draw line of evaluation function
        graphics.setColor(evalcurve); // 192
        Point pointPrev = null;
        for (Entry<Integer, Integer> entry : ratingResult.distribution.entrySet()) {
          int min = entry.getKey();
          int max = ratingResult.distribution_higherKey(min);
          int piy = (int) Math.round((dimension.height - 1) * ratingResult.getRatio(entry.getValue()));
          Point point1 = new Point(index2pixel(min), piy);
          Point point2 = new Point(index2pixel(max), piy);
          if (pointPrev != null)
            graphics.drawLine(pointPrev.x, pointPrev.y, point1.x, point1.y);
          graphics.drawLine(point1.x, point1.y, point2.x, point2.y);
          pointPrev = point2;
        }
        // END: draw line of evaluation function
      }
    }
    // ---
    int zoom = abstractPlugin.zoom();
    graphics.setFont(new Font(Font.DIALOG, Font.BOLD, 12 + zoom));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    String string = rating.toString();
    int width = fontMetrics.stringWidth(string) + 2;
    int pix = (dimension.width - width) / 2 - 1;
    int piy = 10 + zoom; // baseline
    graphics.setColor(Colors.alpha128(Color.WHITE));
    graphics.drawString(string, pix - 1, piy);
    graphics.drawString(string, pix + 1, piy);
    graphics.drawString(string, pix, piy - 1);
    graphics.drawString(string, pix, piy + 1);
    graphics.setColor(Colors.alpha192(Color.darkGray));
    graphics.drawString(string, pix, piy);
    // BEGIN: thin separator line
    if (!hasResult) {
      graphics.setColor(separatorLineColor);
      graphics.drawLine(0, dimension.height - 1, dimension.width, dimension.height - 1);
    }
    // END: thin separator line
  }

  // private int getValuePixelY(RatingResult myRatingResult, int value) {
  // return (int) Math.round((myDimension.height - 1) * (myRatingResult.maxDouble - value) * myRatingResult.inverseInterval);
  // }
  private int index2pixel(int myInt) {
    RatingResult ratingResult = tower.ratingMap.get(rating);
    return myInt * dimension.width / ratingResult.length;
  }

  private int pixel2index(int myInt) {
    RatingResult ratingResult = tower.ratingMap.get(rating);
    return myInt * ratingResult.length / dimension.width;
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    if (tower != null) {
      RatingResult ratingResult = tower.ratingMap.get(rating);
      Point point = mouseEvent.getPoint();
      final int index = pixel2index(point.x);
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1: {
        ratingResult.selection_beg = ratingResult.distribution.lowerKey(index + 1);
        if (ratingResult.selection_end <= ratingResult.selection_beg)
          ratingResult.selectAll();
        fireChange();
        break;
      }
      case MouseEvent.BUTTON2: {
        ratingResult.selection_beg = ratingResult.distribution.lowerKey(index + 1);
        ratingResult.selection_end = ratingResult.distribution_higherKey(index);
        fireChange();
        break;
      }
      case MouseEvent.BUTTON3: {
        ratingResult.selection_end = ratingResult.distribution_higherKey(index);
        if (ratingResult.selection_end < ratingResult.selection_beg)
          ratingResult.selectAll();
        fireChange();
        break;
      }
      }
    }
  }

  @Override
  public void mouseMoved(MouseEvent mouseEvent) {
    if (tower != null) {
      RatingResult ratingResult = tower.ratingMap.get(rating);
      int index = pixel2index(mouseEvent.getPoint().x);
      // myRatingResult.myArrayEval[pixel2index(myMouseEvent.getPoint().x)];
      Entry<Integer, Integer> entry = ratingResult.distribution.lowerEntry(index + 1);
      jComponent.setToolTipText("rating value " + entry.getValue());
    }
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
    if (tower != null)
      if (tower.ratingMap.get(rating).incrementSelectedIndex(mouseWheelEvent.getWheelRotation())) // used to be -wheelRotation
        fireChange();
  }

  private void fireChange() {
    tower.ratingChanged();
  }
}
