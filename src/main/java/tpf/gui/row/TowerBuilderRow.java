// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.SortedSet;

import ch.alpine.sonata.prj.bol.BooleanProjection;
import sys.mat.IntRange;
import tpf.gui.ColorUtil;
import tpf.gui.eng.RenderAttributes;
import tpf.prj.bas.Condition;
import tpf.syn.Tower;
import tpf.syn.bld.TowerBuilder;

public final class TowerBuilderRow extends StackBuilderRow {
  public TowerBuilderRow(TowerBuilder towerBuilder) {
    super(towerBuilder);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    renderImpossible(graphics);
    // ---
    if (towerEvent == null) {
      int height = jComponent_getSize().height;
      TowerBuilder towerBuilder = (TowerBuilder) stackBuilder;
      graphics.setColor(ColorUtil.alpha128(Color.gray));
      for (int ticks : towerBuilder.manualSpice.extraTicks)
        graphics.fillRect(ticks * ticks_unit - 1, 7, 3, height - 8);
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    Tower towerBefore = scoreModel.towerModel.getTowerOver(mouse_ticks);
    // ---
    super.lazyClicked(mouseEvent); // handles buttons in case tower is installed, might change tower
    // ---
    int mouse_bars = getBars(mouseEvent.getPoint());
    if (towerBefore == null && towerEvent == null) {
      TowerBuilder towerBuilder = (TowerBuilder) stackBuilder;
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON2:
        if (!towerBuilder.manualSpice.extraTicks.add(mouse_bars))
          towerBuilder.manualSpice.extraTicks.remove(mouse_bars);
        jComponent.repaint();
        break;
      case MouseEvent.BUTTON3:
        towerBuilder.limit_ticks = towerBuilder.limit_ticks == mouse_bars ? scoreModel.myScore.ticks() : mouse_bars;
        jComponent.repaint();
        break;
      }
    }
  }

  protected void renderImpossible(Graphics2D graphics) {
    if (scoreModel.conditionMap.containsKey(Condition.Contains)) {
      final int height = jComponent_getSize().height;
      int zoom = abstractPlugin.zoom();
      double line_width = RenderAttributes.measureLineWidth(zoom);
      // float width = ticks_unit * 0.333f;
      BooleanProjection booleanProjection = (BooleanProjection) scoreModel.conditionMap.get(Condition.Contains);
      if (booleanProjection.isMeaningful()) {
        IntRange ticksRange = abstractPlugin.getTicksRange();
        graphics.setColor(ColorUtil.alpha064(Color.red));
        for (int ticks : ticksRange.capSet((SortedSet<Integer>) booleanProjection.navigableMap.keySet())) {
          float pix = (float) (ticks * ticks_unit - line_width + 1);
          // float pix = ticks * ticks_unit - width;
          // Paint myPaint = new GradientPaint( //
          // pix, 0, Colors.alpha064(Color.red), //
          // pix + width, 0, Colors.alpha128(Color.red));
          // myGraphics.setPaint(myPaint);
          // Shape myShape = new Rectangle2D.Double(pix, 0, width, height);
          Shape shape = new Rectangle2D.Double(pix, 0, line_width, height);
          graphics.fill(shape);
        }
      }
    }
  }

  public int getBars(Point point) {
    int myInt = abstractPlugin.getTicks_unit();
    return (point.x + myInt / 2) / myInt;
  }
}
