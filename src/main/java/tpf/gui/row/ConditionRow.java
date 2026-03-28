// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.jnt.JointDecomposition;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import sys.mat.IntRange;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.prj.Order1DivProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.ProjectionMatcher;

/** currently, the use of this class is limited to show violations of the booleanProjection constraints. */
public class ConditionRow extends TickedRow {
  public static final Color issueColor = new Color(255, 128, 64, 64);

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 8 + zoom * 2;
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    int height = jComponent_getSize().height;
    graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, height + 2));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    Paint paint = new GradientPaint(0, 0, ColorUtil.alpha064(Color.WHITE), 0, height, issueColor);
    // ---
    NavigableMap<Integer, Integer> pixMap = new TreeMap<>();
    // ---
    for (Entry<Condition, Projection> entry : scoreModel.conditionMap.entrySet()) {
      Projection myProjection = entry.getValue();
      if (myProjection instanceof BooleanProjection booleanProjection) {
        if (booleanProjection.isMeaningful()) {
          IntRange ticksRange = abstractPlugin.getTicksRange( //
              (NavigableSet<Integer>) booleanProjection.navigableMap.keySet());
          for (int ticks : new LinkedList<>(ticksRange.capMap(booleanProjection.navigableMap).keySet())) {
            int pix = pixMap.containsKey(ticks) ? pixMap.get(ticks) : ticks * ticks_unit;
            String myString = "" + booleanProjection.getChar();
            int width = fontMetrics.stringWidth(myString) - 1;
            Shape shape = new Rectangle(pix, 0, width, height);
            addShape(ShapeType.CONDITION, entry.getKey(), new ScoreEntry(ticks, -1), shape);
            graphics.setPaint(paint);
            graphics.fill(shape);
            graphics.setColor(Color.GRAY);
            graphics.drawString(myString, pix, height - 1);
            pixMap.put(ticks, pix + width);
          }
        }
      }
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
      ScoreJoint scoreJoint = new Order1DivProjection().project(ScoreImages.create(scoreModel.myScore, scoreModel.snapshot.scoreArray, 0));
      Joint joint = scoreJoint.navigableMap.get(mouse_ticks);
      if (joint != null) {
        final int division = scoreModel.myScore.division.depthAt(mouse_ticks);
        final int voices = scoreModel.myScore.voices();
        System.out.println("SUPERSET of " + joint.getList());
        // Map<Joint, Integer> myMap = Conditioner.getInstance().getOrder1DivBase().superSetMap(division, myScoreModel.myScore.voices(), myJoint);
        Stream<Joint> stream = Conditioner.getInstance() //
            .getOrder1DivBase().superStream(division, IntRange.positive(voices + 1), joint);
        stream.forEach(entry -> //
        System.out.println(entry.getList() + "   -> " + "number N.A."));
        System.out.println("=================");
        // ---
        List<Integer> list = joint.pitchAnteSorted();
        System.out.println("RINGING is " + list);
        Conditioner.getInstance().getOrder1DivBase().superStreamRinging( //
            // TODO TPF better search input
            division, IntRange.positive(voices), new JointDecomposition(Collections.emptyList(), list, Collections.emptyList())) // previously 0...3
            .forEach(myJointOriginal -> System.out.println("" + myJointOriginal.getList()));
        System.out.println("=================");
      } else {
        System.out.println("joint is null");
      }
      break;
    case MouseEvent.BUTTON2: {
      Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.CONDITION);
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        switch (shapeObject.shapeType) {
        case CONDITION:
          scoreModel.searchThread(new ProjectionMatcher((Condition) shapeObject.object));
          break;
        default:
          break;
        }
      }
      break;
    }
    }
  }

  @Override
  protected boolean hasDragCapability() {
    return true;
  }
}
