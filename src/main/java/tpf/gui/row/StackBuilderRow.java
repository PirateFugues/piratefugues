// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.NavigableSet;
import java.util.Stack;
import java.util.TreeSet;

import sys.gui.MouseUtil;
import sys.mat.IntRange;
import tpf.eng.sub.StackSubscriber;
import tpf.gui.ColorUtil;
import tpf.syn.Tower;
import tpf.syn.bld.StackBuilder;
import tpf.syn.bld.TowerBuilder;
import tpf.syn.bld.TowerEvent;
import tpf.syn.bld.TowerInstruction;

public class StackBuilderRow extends BuilderRow implements StackSubscriber {
  public final StackBuilder stackBuilder;
  protected TowerEvent towerEvent = null;

  @Override
  public void beforeEmit() {
    // n.a.
  }

  @Override
  public void towerProgress(TowerEvent towerEvent) {
    this.towerEvent = towerEvent;
    jComponent.repaint();
  }

  @Override
  public void stackChanged(Stack<Tower> stack) {
    towerEvent = null;
    jComponent.repaint(); // is this necessary
  }

  public StackBuilderRow(StackBuilder stackBuilder) {
    this.stackBuilder = stackBuilder;
    stackBuilder.stackSubscribers.add(this);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    int height = jComponent_getSize().height;
    // ---
    TowerEvent towerEventCopy = towerEvent;
    if (towerEventCopy == null) {
      Tower towerPeek = stackBuilder.stack_peek();
      if (towerPeek != null) {
        int beg = towerPeek.ticks_offset;
        int adv = 0;
        graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        int count = 0;
        for (Tower tower : stackBuilder) {
          int len = tower.getTotalTicks();
          graphics.setColor(ColorUtil.alpha064(ColorUtil.GLOBAL.insertedHint));
          int piw = (len - adv) * ticks_unit;
          graphics.fill3DRect((beg + adv) * ticks_unit, 0, piw, height, true);
          adv = len;
          ++count;
        }
        // ---
        int pix = (beg + adv) * ticks_unit;
        if (stackBuilder.canStepForward())
          graphics.setPaint(
              new GradientPaint(pix, 0, ColorUtil.alpha064(ColorUtil.GLOBAL.insertedHint), pix + ticks_unit, 0, ColorUtil.withAlpha(ColorUtil.GLOBAL.insertedHint, 0)));
        else
          graphics
              .setPaint(new GradientPaint(pix, 0, ColorUtil.alpha064(ColorUtil.GLOBAL.failHint), pix + ticks_unit, 0, ColorUtil.withAlpha(ColorUtil.GLOBAL.failHint, 0)));
        graphics.fillRect(pix, 0, ticks_unit, height);
        // ---
        String string = towerPeek.getFilterSize() + " (" + count + ") " + towerPeek.process;
        graphics.setColor(Color.DARK_GRAY);
        graphics.drawString(string, (beg + adv) * ticks_unit, height - 2);
      }
      // ---
      graphics.setColor(ColorUtil.GLOBAL.insertedHint.darker());
      for (Tower tower : scoreModel.towerModel.myTowerMap.values())
        for (int c0 : IntRange.positive(tower.getTotalTicks()))
          if (0 < tower.jointCount[c0]) {
            int myInt = tower.ticks_offset + c0;
            graphics.drawString("" + tower.jointCount[c0], //
                myInt * ticks_unit + 2, height - 2);
          }
    } else {
      int pin = towerEventCopy.ticksRange.min() * ticks_unit;
      int pix = towerEventCopy.ticksRange.max() * ticks_unit;
      graphics.setColor(ColorUtil.GLOBAL.stackShading);
      graphics.fill3DRect(pin, 0, pix - pin, height, true);
      graphics.setColor(Color.BLACK);
      graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
      graphics.drawString("" + towerEventCopy.size(), pix, height - 2);
    }
    // ---
    TowerInstruction towerInstruction = stackBuilder.getTowerInstructions(0);
    if (stackBuilder instanceof TowerBuilder) {
      // BEGIN: draw limit_ticks
      int pix = towerInstruction.limit_ticks * ticks_unit;
      int piy = 5;
      int width = ticks_unit / 6;
      graphics.setColor(ColorUtil.alpha128(Color.BLACK));
      Polygon polygon = new Polygon();
      polygon.addPoint(0, piy + 0);
      polygon.addPoint(-width, piy + width);
      polygon.addPoint(-width, height);
      polygon.addPoint(width, height);
      polygon.addPoint(width, piy + width);
      polygon.translate(pix, 0);
      graphics.fillPolygon(polygon);
      // END: draw limit_ticks
    }
    if (towerEventCopy == null) { // this used to be different but now it's ok
      // BEGIN: draw mustSet as durations
      graphics.setColor(ColorUtil.withAlpha(Color.lightGray, 192));
      NavigableSet<Integer> navigableSet = towerInstruction.mustSet();
      if (!navigableSet.isEmpty()) {
        IntRange ticksRange = abstractPlugin.getTicksRange(navigableSet);
        ticksRange = new IntRange(ticksRange.min(), Math.min(ticksRange.max(), navigableSet.last()));
        for (int myInt : ticksRange.capSet(navigableSet)) {
          int pix = myInt * ticks_unit + 1;
          int piw = (navigableSet.higher(myInt) - myInt) * ticks_unit - 2;
          graphics.fill3DRect(pix, 1, piw, 3, true);
        }
      }
      // END: draw mustSet as durations
      // BEGIN: draw canSet as separators
      {
        NavigableSet<Integer> set = new TreeSet<>(towerInstruction.canSet());
        set.removeAll(towerInstruction.mustSet());
        IntRange ticksRange = abstractPlugin.getTicksRange(navigableSet);
        for (int ticks : ticksRange.capSet(set))
          graphics.fill3DRect(ticks * ticks_unit, 0, 3, 6, false);
      }
      // END: draw canSet as separators
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    final int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    // final int mouse_bars = myAbstractFrame.getBars(myMouseEvent.getPoint());
    // Tower myTowerBefore = myScoreModel.getTowerOver(mouse_bars);
    // ---
    if (stackBuilder.isComputing) {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON3:
        stackBuilder.continueComputing = false;
        break;
      }
    } else {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        if (stackBuilder.canStepForward()) {
          stackBuilder.treadForward(mouse_ticks, MouseUtil.withCtrl(mouseEvent) ? 1 : null);
          return; // since treadForward does multitasking, we better ensure that no other ops on stack
        }
        break;
      }
      Tower tower = stackBuilder.stack_peek();
      if (tower != null) {
        if (tower.ticks_offset <= mouse_ticks && mouse_ticks < tower.ticks_offset + tower.getTotalTicks()) {
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON2:
            stackBuilder.finalizeStack();
            break;
          case MouseEvent.BUTTON3:
            stackBuilder.stepBack();
            jComponent.repaint();
            break;
          }
        }
      }
    }
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    Tower tower = scoreModel.towerModel.getTowerOver(mouse_ticks);
    if (tower != null)
      if (tower.incrementSelection(wheelRotation))
        scoreModel.towerModel.install(tower);
  }
}
