// code by jph
package tpf.plg;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import tpf.gui.GlobalSwitch;
import tpf.gui.MeasureCounter;
import tpf.gui.win.AbstractFrame;

public abstract class ScrollablePlugin extends AbstractPlugin {
  JTextField jTextFieldMeasure;
  final JScrollBar horizontalScrollBar;

  public ScrollablePlugin() {
    jScrollPane = new JScrollPane(rowPanelCenter.jPanel, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
    // myJScrollPane.setColumnHeaderView(new JLabel("Hello"));
    jScrollPane.setRowHeaderView(rowPanelHeader.jPanel);
    jScrollPane.getRowHeader().setOpaque(false);
    jScrollPane.setOpaque(false);
    jScrollPane.setBorder(null); // recently added
    jViewport = jScrollPane.getViewport();
    jViewport.setOpaque(false);
    jViewport.addChangeListener(myChangeEvent -> {
      Rectangle rectangle = jViewport.getViewRect();
      abstractFrame.myViewportX = rectangle.x;
    });
    jScrollPane.setCorner(ScrollPaneConstants.LOWER_RIGHT_CORNER, new ResizeCorner(true, false).jLabel);
    horizontalScrollBar = jScrollPane.getHorizontalScrollBar();
    horizontalScrollBar.setPreferredSize(new Dimension(0, addToHeight()));
    horizontalScrollBar.addAdjustmentListener(myAdjustmentEvent -> {
      if (myAdjustmentEvent.getValueIsAdjusting()) // user manipulation
        scoreModel.auto_scroll = false;
    });
    jTextFieldMeasure = new JTextField();
    jTextFieldMeasure.setBorder(new EmptyBorder(0, 0, 0, 0));
    jTextFieldMeasure.setOpaque(true);
    jTextFieldMeasure.setHorizontalAlignment(SwingConstants.CENTER);
    jTextFieldMeasure.setToolTipText("measure in view");
    jTextFieldMeasure.addActionListener(myActionEvent -> {
      try {
        int index = Integer.parseInt(jTextFieldMeasure.getText());
        MeasureCounter measureCounter = scoreModel.getMeasureCounter();
        ensureVisible(measureCounter.ticksOfMeasure(index));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    });
    jScrollPane.setCorner(ScrollPaneConstants.LOWER_LEFT_CORNER, jTextFieldMeasure);
  }

  /** setViewAtTicks aligns the lhs of the view-port to ticks however, this behavior can be
   * overwritten
   * 
   * @param ticks */
  final void setViewAtTicks(int ticks) {
    Point myPoint = jViewport.getViewPosition();
    myPoint.x = ticks * getTicks_unit();
    jViewport.setViewPosition(myPoint);
    // updateJTextFieldMeasure();
  }

  @Override
  public final Dimension initSizeBasedOnZoom(int zoom) {
    // System.out.println(getClass().getSimpleName() + " init based on zoom " + zoom);
    int ticks_unit = getTicks_unit();
    horizontalScrollBar.setBlockIncrement(ticks_unit * scoreModel.myScore.measure());
    horizontalScrollBar.setUnitIncrement(ticks_unit);
    return super.initSizeBasedOnZoom(zoom);
  }

  @Override
  public final void notifyActive(AbstractFrame abstractFrame) {
    // System.out.println(getClass().getSimpleName() + " notify active");
    Point point = abstractFrame.getViewpoint();
    if (!jViewport.getViewPosition().equals(point))
      jViewport.setViewPosition(point);
    // int ticks_unit = getTicks_unit();
    // myHorizontalScrollBar.setBlockIncrement(ticks_unit * myScoreModel.myScore.measure());
    // myHorizontalScrollBar.setUnitIncrement(ticks_unit);
    if (!abstractRowList.isEmpty())
      abstractRowList.get(0).jComponent.requestFocus();
  }

  @Override
  public final int addToHeight() {
    return 20; // myHorizontalScrollBar.setPreferredSize
  }

  @Override
  public final BufferedImage getViewportImage() {
    Dimension dimension = initSizeBasedOnZoom(abstractFrame.zoom);
    final Rectangle rectangle;
    if (GlobalSwitch.debugFeaturesOn.isSelected()) {
      System.out.println("debugFeaturesOn: large ViewportImage");
      rectangle = new Rectangle(0, 0, dimension.width, dimension.height);
    } else
      rectangle = jViewport.getViewRect();
    return getImage(rectangle.x, rectangle.width);
  }
}
