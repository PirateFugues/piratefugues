// code by jph
package tpf.syn.sel;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;

import sys.col.Colors;
import sys.gui.ComponentFactory;
import sys.gui.MouseUtil;
import tpf.eng.sub.SelectorSubscriber;
import tpf.gui.row.AbstractRow;
import tpf.prj.cmp.Rating;

public class EmotionRow extends AbstractRow {
  public static final Color statusColor = new Color(64, 192, 64);
  public static final Color emotionColor = new Color(192, 192, 128);
  public static final Color singleColor = new Color(192, 64, 64);
  public static final ImageIcon image = ComponentFactory.getIcon("cover/russell300.png");
  // ---
  public SelectorSubscriber selectorSubscriber = new SelectorSubscriber() {
    @Override
    public void weightsChanged() {
      jComponent.repaint();
    }

    @Override
    public void humanSet(Rating myRating, double myDouble) {
      // n.a.
    }
  };

  @Override
  public int getPreferredRowHeight(int zoom) {
    return (int) Math.round(300 * (1 + zoom * 0.125 * 0.5));
  }

  void renderBackground(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    int size = Math.min(dimension.width, dimension.height);
    graphics.drawImage(image.getImage(), 0, 0, size, size, jPanel);
  }

  @Override
  protected void render(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    int size = Math.min(dimension.width, dimension.height);
    WeightedSelector weightedSelector = scoreModel.selectorModel.getActiveSelector();
    switch (weightedSelector.getSelector()) {
    case CONFIG:
      graphics.setColor(Color.gray);
      graphics.drawString("weights defined in rating plugin", 1, 12);
      break;
    case STATUS: {
      renderBackground(graphics);
      StatusSelector statusSelector = (StatusSelector) weightedSelector;
      for (Emoticon emoticon : statusSelector.list)
        drawEmoticon(graphics, emoticon.toPoint(size), statusColor);
      if (statusSelector.active != null) {
        Point point = statusSelector.active.toPoint(size);
        graphics.setColor(Colors.alpha128(Color.gray));
        graphics.drawOval(point.x - 8, point.y - 8, 16, 16);
      }
      break;
    }
    case EMOTION: {
      renderBackground(graphics);
      EmotionSelector emoticonSelector = (EmotionSelector) weightedSelector;
      for (Emoticon emoticon : emoticonSelector.statusSelector.list)
        drawEmoticon(graphics, emoticon.toPoint(size), emotionColor);
      Point point = emoticonSelector.emoticon.toPoint(size);
      drawEmoticon(graphics, point, singleColor);
      // Point myPoint = myStatusSelector.myActive.toPoint(size);
      graphics.setColor(Colors.alpha128(Color.gray));
      graphics.drawOval(point.x - 8, point.y - 8, 16, 16);
      break;
    }
    case RANDOM:
      break;
    }
  }

  private static void drawEmoticon(Graphics2D graphics, Point point, Color color) {
    graphics.setColor(Colors.alpha128(color));
    graphics.fillOval(point.x - 4, point.y - 4, 9, 9);
    graphics.setColor(Colors.alpha192(color));
    graphics.fillOval(point.x - 2, point.y - 2, 5, 5);
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    WeightedSelector weightedSelector = scoreModel.selectorModel.getActiveSelector();
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      updateEmotion(mouseEvent.getPoint(), false);
      break;
    case MouseEvent.BUTTON2:
      if (weightedSelector.getSelector().equals(Selector.STATUS)) {
        StatusSelector statusSelector = (StatusSelector) weightedSelector;
        Emoticon emoticon = new Emoticon();
        emoticon.map.putAll(scoreModel.selectorModel.map.get(Selector.CONFIG).weights);
        emoticon.setLocation(mouseEvent.getPoint(), getSize());
        statusSelector.list.add(emoticon);
        statusSelector.active = emoticon;
        scoreModel.selectorModel.setActive(scoreModel.selectorModel.activeSelector);
      }
      break;
    case MouseEvent.BUTTON3:
      if (weightedSelector.getSelector().equals(Selector.STATUS)) {
        StatusSelector statusSelector = (StatusSelector) weightedSelector;
        boolean myBoolean = statusSelector.removeClosest(mouseEvent.getPoint(), getSize());
        if (myBoolean)
          scoreModel.selectorModel.setActive(scoreModel.selectorModel.activeSelector);
      }
      break;
    }
    jComponent.repaint();
  }

  @Override
  public void mouseDragged(MouseEvent mouseEvent) {
    if ((mouseEvent.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == InputEvent.BUTTON1_DOWN_MASK) {
      WeightedSelector weightedSelector = scoreModel.selectorModel.getActiveSelector();
      if (weightedSelector.getSelector().equals(Selector.STATUS))
        if (MouseUtil.withCtrl(mouseEvent)) {
          updateEmotion(mouseEvent.getPoint(), true);
          jComponent.repaint();
        }
      // ---
      if (weightedSelector.getSelector().equals(Selector.EMOTION)) {
        updateEmotion(mouseEvent.getPoint(), true);
        jComponent.repaint();
      }
    }
  }

  double getSize() {
    Dimension dimension = jComponent_getSize();
    return Math.min(dimension.width, dimension.height);
  }

  void updateEmotion(Point point, boolean relocate) {
    Dimension dimension = jComponent_getSize();
    double size = Math.min(dimension.width, dimension.height);
    WeightedSelector weightedSelector = scoreModel.selectorModel.getActiveSelector();
    switch (weightedSelector.getSelector()) {
    case STATUS: {
      StatusSelector statusSelector = (StatusSelector) weightedSelector;
      statusSelector.active = statusSelector.getClosest(point, size);
      if (relocate)
        statusSelector.setClosest(point, size);
      break;
    }
    case EMOTION: {
      EmotionSelector emoticonSelector = (EmotionSelector) weightedSelector;
      emoticonSelector.setReference(point, size);
      break;
    }
    default:
      break;
    }
    scoreModel.selectorModel.setActive(scoreModel.selectorModel.activeSelector);
  }
}
