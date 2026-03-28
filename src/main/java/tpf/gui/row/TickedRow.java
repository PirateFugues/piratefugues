// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.Set;

import javax.swing.JViewport;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.scr.Score;
import sys.gui.MouseUtil;
import sys.mat.IntRange;
import tpf.cfg.GlobalSwitch;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeCollection;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.ttf.LyricsFont;
import tpf.plg.ScorePlugin;
import tpf.syn.Tower;
import tpf.syn.bld.InlayBuilderSubscriber;
import tpf.syn.ins.Instruction;

public abstract class TickedRow extends AbstractRow {
  private MouseListener mouseListener = new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent mouseEvent) {
      scoreModel.auto_scroll = false;
    }
  };

  public TickedRow() {
    jComponent.addMouseListener(mouseListener);
    jComponent.addMouseWheelListener(_ -> scoreModel.auto_scroll = false);
    // ---
    if (hasDragCapability()) {
      MouseAdapter mouseAdapter = new MouseAdapter() {
        static final int accelerate = 3;
        // ---
        int mouse_ante;
        boolean isDirty;
        boolean isDragged;

        @Override
        public void mousePressed(MouseEvent mouseEvent) {
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON1:
            mouse_ante = mouseEvent.getLocationOnScreen().x;
            isDragged = (mouseEvent.getModifiersEx() & (InputEvent.ALT_DOWN_MASK | InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK)) == 0;
            isDirty = true;
            break;
          }
        }

        @Override
        public void mouseDragged(MouseEvent mouseEvent) {
          if (isDragged) {
            if (isDirty) {
              jComponent.setCursor(new Cursor(Cursor.W_RESIZE_CURSOR));
              isDirty = false;
            }
            int mouse_post = mouseEvent.getLocationOnScreen().x;
            int delta = mouse_post - mouse_ante;
            if (delta != 0) {
              mouse_ante = mouse_post;
              JViewport myJViewport = abstractPlugin.jViewport;
              Point myPoint = myJViewport.getViewPosition();
              int pix = myPoint.x - delta * accelerate;
              pix = Math.min(Math.max(0, pix), jComponent_getSize().width - myJViewport.getVisibleRect().width);
              if (pix != myPoint.x) {
                if (pix == 0)
                  scoreModel.displayConfiguration.flashString("at start");
                myJViewport.setViewPosition(new Point(pix, myPoint.y));
              }
            }
          }
        }

        @Override
        public void mouseReleased(MouseEvent mouseEvent) {
          if (isDragged) {
            isDragged = false;
            jComponent.setCursor(null);
          }
        }
      };
      jComponent.addMouseListener(mouseAdapter);
      jComponent.addMouseMotionListener(mouseAdapter);
    }
  }

  protected void renderTowerMacro(Graphics2D graphics, double ticks_unit) {
    graphics.setColor(towerMacroColor);
    // ---
    int height = jComponent_getSize().height;
    for (Entry<Integer, Tower> entry : scoreModel.towerModel.myTowerMap.entrySet())
      graphics.fill(new Rectangle2D.Double( //
          entry.getKey() * ticks_unit, 0, //
          entry.getValue().getTotalTicks() * ticks_unit, height));
  }

  @Override
  public final void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
    int mouse_ticks = getTicksFromPoint(mouseWheelEvent.getPoint());
    if (MouseUtil.withCtrl(mouseWheelEvent))
      mouseWheelMoved_Ctrl(mouseWheelEvent, mouseWheelEvent.getWheelRotation());
    else //
    if ((mouseWheelEvent.getModifiersEx() & InputEvent.SHIFT_DOWN_MASK) == InputEvent.SHIFT_DOWN_MASK)
      mouseWheelMovedShift(mouseWheelEvent, mouseWheelEvent.getWheelRotation());
    else
      mouseWheelMoved_Plain(mouseWheelEvent, mouse_ticks, mouseWheelEvent.getWheelRotation());
  }

  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    // empty by default
  }

  public void mouseWheelMoved_Ctrl(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    // empty by default
  }

  public void mouseWheelMovedShift(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    // empty by default
  }

  protected final int getTicksFromPoint(Point point) {
    return point.x / ticks_unit; //
  }

  protected final Color getMeasureColor() {
    return getMeasureColor(.666);
  }

  /** @param alpha =.666 is the default
   * @return */
  protected final Color getMeasureColor(double alpha) {
    return scoreModel.displayConfiguration.getColor(new Attributes(), .8, 1, alpha); // .8, 1, 1 // AbstractRow.measureColor
  }

  protected final int getLineWidth() {
    return abstractPlugin.zoom() < 3 ? 1 : 2;
  }

  protected void renderMeasureLines(Graphics2D graphics) {
    graphics.setColor(getMeasureColor());
    Rectangle rectangle = abstractPlugin.jViewport_getViewRect();
    int width = rectangle.x + rectangle.width;
    int height = jComponent_getSize().height;
    Score score = scoreModel.myScore;
    int measure = score.measure();
    final int piw = measure * ticks_unit;
    int pix = (rectangle.x / piw) * piw;
    if (0 < piw) {
      int wid = getLineWidth();
      if (2 <= wid)
        --pix;
      while (pix < width) {
        graphics.fillRect(pix, 0, wid, height);
        pix += piw;
      }
    }
  }

  /** draw helper lines at ticks, myGraphics.setColor needs to be called beforehand
   * 
   * @param graphics
   * @param piy */
  protected void renderMeasureHelper(Graphics graphics, Color color) {
    graphics.setColor(color);
    renderMeasureHelper(graphics, abstractPlugin.jViewport_getViewRect(), 1);
  }

  protected void renderMeasureHelper(Graphics graphics, Rectangle rectangle, int factor) {
    int width = rectangle.x + rectangle.width;
    int piy = jComponent_getSize().height / 2;
    Score score = scoreModel.myScore;
    int measure = score.measure();
    int ticks_min = ((rectangle.x / ticks_unit) / measure) * measure;
    List<Integer> list = score.division.getList();
    Set<Integer> set = new HashSet<>();
    for (int c1 : IntRange.positive(list.size())) {
      int p1y = piy - Math.max(0, 3 - (c1 + 1) / 2) * factor;
      int p2y = piy + Math.max(0, 3 - c1 / 2) * factor;
      for (int c0 = 0; c0 < measure; c0 += list.get(c1))
        if (set.add(c0)) {
          int pix = (ticks_min + c0) * ticks_unit + ticks_unit / 2;
          while (pix < width) {
            graphics.drawLine(pix, p1y, pix, p2y);
            pix += measure * ticks_unit;
          }
        }
    }
  }

  protected void setTextFont(Graphics2D graphics, LyricsFont lyricsFont) {
    int zoom = abstractPlugin.zoom();
    int style = Font.PLAIN; //
    // style = zoom <= 2 ? Font.PLAIN : Font.BOLD;
    float size = lyricsFont.getSizeForE(1.6f * (3 + zoom)); // same formula as ivory_unit = 3 + zoom
    Font font = lyricsFont.deriveFont(style, size);
    graphics.setFont(font);
  }

  protected final int renderLyrics(Graphics2D graphics, //
      NavigableMap<Integer, String> navigableMap, int voice, boolean alignTop) {
    FontMetrics fontMetrics = graphics.getFontMetrics(); // setTextFont(myGraphics, myScoreModel.myDisplayConfiguration.myLyricsFont);
    final int height = jComponent_getSize().height;
    // TODO TPF this used to be getAscent(), also should use getMaxDescent() somewhere
    final int semi = fontMetrics.getMaxAscent() - 2;
    final Color color = scoreModel.displayConfiguration.getColor(new Attributes(), 1, .5, .82); // previously a=0.9
    int max_texth = 0;
    // ---
    IntRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) navigableMap.keySet());
    for (Entry<Integer, String> entry : ticksRange.capMap(navigableMap).entrySet()) {
      final int ticks = entry.getKey();
      String[] splits = entry.getValue().split("\\|");
      int texth = semi * splits.length + 3;
      max_texth = Math.max(max_texth, texth);
      int width = ticks_unit;
      for (String string : splits)
        width = Math.max(width, fontMetrics.stringWidth(string));
      int pix = ticks * ticks_unit;
      Integer next = navigableMap.higherKey(ticks);
      if (next == null)
        next = scoreModel.myScore.ticks();
      // if (next != null) {
      pix = Math.min(pix, Math.max(0, next * ticks_unit - width - 2));
      // }
      // TODO TPF check for visibility
      Rectangle rectangle = new Rectangle(pix, alignTop ? 0 : height - texth, width + 2, texth);
      addShape(ShapeType.LYRIC, entry.getValue(), new ScoreEntry(ticks, voice), rectangle);
      graphics.setColor(ColorUtil.alpha064(Color.WHITE)); // white
      graphics.fill(rectangle);
      graphics.setColor(Color.lightGray);
      graphics.drawLine(rectangle.x, rectangle.y, rectangle.x, rectangle.y + 2);
      graphics.drawLine(rectangle.x, rectangle.y, rectangle.x + ticks_unit, rectangle.y + 0);
      // ---
      double count = 0; // 1 - mySplit.length * 0.5;
      graphics.setColor(color); // Color.darkGray
      for (String string : splits)
        graphics.drawString(string, pix + 1, rectangle.y + (int) (semi * ++count));
    }
    return max_texth;
  }

  protected void renderInstruction(Graphics2D graphics, ScoreEntry scoreEntry, Instruction instruction) {
    int pix = scoreEntry.ticks() * ticks_unit;
    int height = jComponent_getSize().height;
    Shape shape = new Rectangle(pix, 0, ticks_unit, height);
    addShape(ShapeType.INSTRUCTION, instruction, scoreEntry, shape);
    graphics.setPaint(new GradientPaint(pix, 0, ColorUtil.alpha064(Color.WHITE), pix, height, ColorUtil.alpha064(instruction.color)));
    // myGraphics.fillRect(pix, 0, ticks_unit, height);
    graphics.fill(shape);
    FontMetrics fontMetrics = graphics.getFontMetrics();
    graphics.setPaint(new GradientPaint(pix, 0, ColorUtil.alpha128(instruction.color.darker()), pix, height, ColorUtil.alpha128(Color.lightGray)));
    graphics.drawString(instruction.myChar, pix + (ticks_unit - fontMetrics.stringWidth(instruction.myChar)) / 2, height - 2);
  }

  /** opjects that have mouse interaction capability are added to the collection during the draw pass */
  private final ShapeCollection shapeCollection = new ShapeCollection();

  @Override
  protected final void render(Graphics2D graphics) {
    int height = jComponent_getSize().height;
    {
      IntRange ticksRange = scoreModel.displayConfiguration.matchRange;
      if (ticksRange != null) {
        Color color = new Color(245, 245, 245, 96);
        graphics.setColor(color); // Colors.alpha064(Colors.panel) selection
        graphics.fillRect(ticksRange.min() * ticks_unit, 0, ticksRange.getWidth() * ticks_unit, height);
      }
    }
    // ---
    renderMeasureLines(graphics);
    // ---
    if (shapeHint != null) {
      graphics.setColor(ColorUtil.alpha128(Color.WHITE));
      graphics.fill(shapeHint.shape);
    }
    // ---
    shapeCollection.clear();
    renderShapes(graphics);
    // ---
    if (shapeHint != null) {
      Rectangle rectangle = shapeHint.shape.getBounds();
      Shape shape = new RoundRectangle2D.Double(rectangle.x, rectangle.y, rectangle.width, rectangle.height - 1, 6, 6);
      graphics.setColor(ColorUtil.alpha128(ColorUtil.GLOBAL.SELECTION));
      graphics.draw(shape); // myShapeHint.myShape
    }
    // ---
    if (0 <= scoreModel.displayConfiguration.redline_ticks) {
      graphics.setColor(redlineColor);
      int ticks = (int) Math.round(scoreModel.displayConfiguration.redline_ticks * ticks_unit);
      graphics.drawLine(ticks, 0, ticks, jComponent_getSize().height - 1);
    }
    // ---
    if (GlobalSwitch.GLOBAL.debugFeaturesOn)
      for (ShapeObject shapeObject : shapeCollection) {
        graphics.setColor(shapeObject.shapeType.getColor(1, .75, .25));
        graphics.draw(shapeObject.shape);
      }
  }

  protected abstract void renderShapes(Graphics2D graphics);

  protected boolean hasDragCapability() {
    return false;
  }

  // ---
  protected void addShape(ShapeType shapeType, Object object, ScoreEntry scoreEntry, Shape shape) {
    shapeCollection.add(new ShapeObject(shapeType, object, scoreEntry, shape));
  }

  protected Optional<ShapeObject> getShapeAt(Point2D point2D, Set<ShapeType> set) {
    return shapeCollection.findFirst(point2D, set);
  }

  protected Optional<ShapeObject> getShapeAt(Point2D point2D, ShapeType shapeType) {
    return getShapeAt(point2D, EnumSet.of(shapeType));
  }

  // ---
  private ShapeObject shapeHint = null;
  private static final ShapeObject DUMMY = new ShapeObject(ShapeType.PLAY_START, null, new ScoreEntry(0, 0), new Rectangle());

  void setShapeHint(ShapeObject shapeObject) {
    if (shapeHint == null)
      shapeHint = DUMMY;
    if (shapeHint.compareTo(shapeObject) != 0 || !shapeHint.shape.getBounds().equals(shapeObject.shape.getBounds())) {
      shapeHint = shapeObject;
      jComponent.repaint();
    }
  }

  protected void setShapeHintNull() {
    boolean myBoolean = shapeHint != null;
    shapeHint = null;
    if (myBoolean)
      jComponent.repaint();
  }

  @Override
  public void mouseExited(MouseEvent mouseEvent) {
    setShapeHintNull();
  }

  @Override
  public void mouseMoved(MouseEvent mouseEvent) { // TODO TPF make this final and use abstract nested
    Optional<ShapeObject> optional = shapeCollection.findFirst(mouseEvent.getPoint(), ShapeType.hover);
    if (optional.isPresent()) {
      ShapeObject shapeObject = optional.orElseThrow();
      setShapeHint(shapeObject);
      return;
    }
    setShapeHintNull();
  }

  protected void appendInlayBuilderSubscriber(VoiceModel voiceModel, ScorePlugin scorePlugin) {
    voiceModel.scoreModel.inlayBuilderSubscribers.add( //
        new InlayBuilderSubscriber() {
          @Override
          public void detectedAt(int ticks, int voice) {
            if (voiceModel.getIndex() == voice && scorePlugin.isVisible(ticks))
              jComponent.repaint();
          }

          @Override
          public void searchStatus(boolean changed, NavigableSet<Integer> navigableSet, Integer myTicks) {
            // n.a.
          }

          @Override
          public void stateChanged(boolean searching) {
            // n.a.
          }
        });
  }
}
