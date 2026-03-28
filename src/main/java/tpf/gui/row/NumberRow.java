// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.LinkedList;
import java.util.NavigableSet;
import java.util.Optional;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.prj.bol.TicksProjection;
import ch.alpine.tensor.ext.Hue;
import sys.mat.IntRange;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.prj.JointProjection;
import tpf.prj.Super1SetProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.JointMatcher;
import tpf.syn.bld.ConditionBuilder;

public class NumberRow extends TickedRow {
  static final int cutoff = 20;
  static final Color[] defaultShading = new Color[cutoff + 1];
  static {
    for (int c0 : IntRange.positive(defaultShading.length))
      defaultShading[c0] = Hue.of( //
          2 / 3., //
          c0 / (double) cutoff, //
          1, .5); // a = 0.5
  }

  public static Color getDefaultShading(int value) {
    return defaultShading[Math.min(value, cutoff)];
  }

  public static Color getDefaultFontColor(int value) {
    int color = Math.min(value, cutoff);
    return defaultShading[color < cutoff / 2 ? cutoff : 0];
  }

  // ---
  final Color[] myColor;
  final ConditionBuilder conditionBuilder;
  final TicksProjection<?> ticksProjection;

  public NumberRow(ConditionBuilder conditionBuilder, TicksProjection<?> ticksProjection) {
    this.myColor = defaultShading;
    this.conditionBuilder = conditionBuilder;
    this.ticksProjection = ticksProjection;
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    if (!Conditioner.getInstance().isEmpty()) {
      boolean isShaded = isShaded();
      int height = jComponent_getSize().height;
      // myTicksProjection.e
      NavigableSet<Integer> navigableSet = getKeySet();
      IntRange ticksRange = abstractPlugin.getTicksRange(navigableSet);
      Collection<Integer> collection = new LinkedList<>(ticksRange.capSet(navigableSet));
      for (int ticks : collection) {
        Integer myInteger = navigableSet.higher(ticks); // rename
        int length = myInteger == null ? scoreModel.myScore.ticks() : myInteger;
        length -= ticks;
        Shape shape = new Rectangle(ticks * ticks_unit, 0, length * ticks_unit, height);
        int value = ticksProjection.getInteger(ticks);
        addShape(ShapeType.NUMBER, value, ScoreEntry.ticksMark(ticks), shape);
        if (isShaded) {
          // TODO TPF make colors subject to
          // int value = myTicksProjection.getInteger(ticks);
          graphics.setColor(myColor[Math.min(value, cutoff)]);
          graphics.fill(shape);
        }
      }
      if (5 < ticks_unit) {
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, height + 2));
        for (int ticks : collection) {
          int value = ticksProjection.getInteger(ticks);
          final Color myForeground;
          if (isShaded) {
            int color = Math.min(value, cutoff);
            myForeground = myColor[color < cutoff / 2 ? cutoff : 0];
          } else
            myForeground = Color.GRAY;
          graphics.setColor(ColorUtil.withAlpha(myForeground, 192));
          graphics.drawString("" + value, ticks_unit * ticks + 1, height);
        }
      }
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.NUMBER);
    if (optional.isPresent()) {
      ShapeObject shapeObject = optional.orElseThrow();
      final int ticks = shapeObject.getTicks();
      // Order0Mod Order0Raw Order1Div
      if (ticksProjection instanceof JointProjection jointProjection) {
        ScoreImages scoreImages = new ScoreImages(scoreModel.myScore, scoreModel.snapshot.scoreArray, null);
        ScoreJoint scoreJoint = jointProjection.project(scoreImages, Math.max(0, ticks - 1), ticks + 1);
        if (scoreJoint.navigableMap.containsKey(ticks)) {
          Joint joint = scoreJoint.navigableMap.get(ticks);
          scoreModel.searchThread(new JointMatcher(jointProjection, joint));
        }
      }
      // Super1SetProjection is not accounted for yet
      if (ticksProjection instanceof Super1SetProjection super1SetProjection) {
        Collection<Relation> collection = super1SetProjection.navigableMap.get(ticks);
        if (collection != null) {
          collection.forEach(System.out::println);
          System.out.println("----------");
        }
      }
    }
  }

  NavigableSet<Integer> getKeySet() {
    return (NavigableSet<Integer>) ticksProjection.navigableMap.keySet();
  }

  @Override
  public void mouseMoved(MouseEvent mouseEvent) {
    super.mouseMoved(mouseEvent);
    // ---
    Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.NUMBER);
    String string = optional.isPresent() ? optional.orElseThrow().object.toString() : null;
    jComponent.setToolTipText(string);
  }

  boolean isShaded() {
    Condition condition = Condition.getCondition(ticksProjection);
    return conditionBuilder == null //
        || conditionBuilder.getUseless().contains(condition) //
        || conditionBuilder.conditionSet.contains(condition);
  }

  public static int rowHeight(int zoom) {
    return 7 + zoom;
  }

  @Override
  public final int getPreferredRowHeight(int zoom) {
    return rowHeight(zoom);
  }

  @Override
  protected boolean hasDragCapability() {
    return true;
  }
}
