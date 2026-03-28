// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.cfg.GlobalSwitch;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.ComponentFactory;
import tpf.gui.eng.ModernRender;
import tpf.gui.eng.RenderAttributes;

public abstract class StaffRow extends TickedRow {
  static final ImageIcon iconPlay = ComponentFactory.getIcon("icon.pls.png");
  public static final Color shading_single = new Color(224, 224, 64, 64);
  public static final Color shading_multi = new Color(64 + 16, 128 + 32, 64 + 16, 32); // new Color(64, 128, 64, 32);
  static final Color variation_live = new Color(255, 0, 0, 128);
  static final Color variation_hold = new Color(0, 0, 255, 128);
  // ---
  private static final Color[] measureHelperColor = new Color[] { //
      Color.BLACK, new Color(128, 128, 128, 64), new Color(176, 176, 176, 64) };
  private static final Color[] measureHelperColor_debug = new Color[] { //
      Color.BLACK, new Color(0, 0, 255, 64), new Color(255, 0, 0, 64), new Color(128, 128, 128, 64), measureHelperColor[2] };
  // ---
  /** macroRow uses this as pitch unit */
  public int ivory_unit = 1;
  /** for performance: assign "ivory_zero=getIvory_zero();" in render() */
  public int ivory_zero;

  public abstract Clef getStaffClef();

  abstract int getIvory_zero();

  protected Ivory getIvory(Point point) {
    return Ivory.from(Math.min(Math.max(0, (int) Math.round((ivory_zero - point.y) / (double) ivory_unit)), Ivory.SIZE - 1));
  }

  protected int getWhite(Point point) {
    return getIvory(point).white();
  }

  public Point getPoint(int ticks, int ivory) { // only used by renderBridges
    return new Point(ticks * ticks_unit + ticks_unit / 2, ivory_zero - ivory * ivory_unit);
  }

  protected RenderAttributes createRenderAttributes(VoiceModel voiceModel) {
    Score myScore = scoreModel.myScore;
    // Voice myVoice = voiceModel.voice;
    // ---
    RenderAttributes renderAttributes = new RenderAttributes();
    renderAttributes.zoom = abstractPlugin.abstractFrame.zoom;
    renderAttributes.segment = myScore.division.valueAtSafe(scoreModel.displayConfiguration.beamDepth);
    renderAttributes.ivory_unit = ivory_unit;
    renderAttributes.ivory_zero = ivory_zero;
    renderAttributes.ticks_unit = ticks_unit;
    renderAttributes.height = jComponent_getSize().height;
    renderAttributes.quarter = myScore.quarter;
    renderAttributes.slope_damping = scoreModel.displayConfiguration.beamSlopeDamping;
    renderAttributes.stemHeight = scoreModel.displayConfiguration.stemHeight;
    renderAttributes.noteFlavor = scoreModel.displayConfiguration.noteFlavor;
    renderAttributes.keySignature = myScore.keySignature;
    renderAttributes.colorMeasure = getMeasureColor();
    renderAttributes.clef = getStaffClef(); // myVoice.myClef;
    renderAttributes.stem = voiceModel.stem;
    renderAttributes.imageObserver = abstractPlugin.abstractFrame.jDialog;
    return renderAttributes;
  }

  /** draw std 5 measure lines
   * 
   * @param graphics
   * @param clef */
  protected void staffMeasureLines(Graphics2D graphics, Clef clef) {
    graphics.setColor(getMeasureColor());
    Rectangle rectangle = abstractPlugin.jViewport_getViewRect();
    // code redundant to AbstractRender::drawLedgerLines
    double width = RenderAttributes.measureLineWidth(abstractPlugin.zoom());
    double back = (width - 1) / 2;
    for (int ivory : clef.helperLines) {
      double piy = ivory_zero - ivory_unit * ivory - back;
      graphics.fill( //
          new Rectangle2D.Double(rectangle.x, piy, rectangle.width, width));
    }
  }

  /** renders vertical lines that go from the lowest to highest of the five note lines
   * 
   * @param graphics */
  void staffMeasureHelper(Graphics graphics, Clef clef) {
    Color[] color = GlobalSwitch.GLOBAL.debugFeaturesOn ? measureHelperColor_debug : measureHelperColor;
    Rectangle rectangle = abstractPlugin.jViewport_getViewRect();
    int width = rectangle.x + rectangle.width;
    Score score = scoreModel.myScore;
    int ticks_min = score.division.floorToMeasure(rectangle.x / ticks_unit);
    // ---
    int measure = score.measure();
    Set<Integer> set = new HashSet<>();
    int p1y = ivory_zero - ivory_unit * clef.helperLines.first();
    int p2y = ivory_zero - ivory_unit * clef.helperLines.last();
    for (int c1 : IntRange.positive(Math.min(score.division.maxDepth, color.length))) {
      graphics.setColor(color[c1]);
      int delta = score.division.valueAtSafe(c1);
      for (int c0 = 0; c0 < measure; c0 += delta)
        if (set.add(c0) && 0 < c1) {
          int pix = (ticks_min + c0) * ticks_unit;
          while (pix < width) {
            graphics.drawLine(pix, p1y, pix, p2y);
            pix += measure * ticks_unit;
          }
        }
    }
  }

  /** draw helper lines that subdivide measure
   * 
   * @param myGraphics
   * @param myClef
   * @param myScore */
  void staffMeasureSubdividers(Graphics myGraphics, Clef myClef, Score myScore) {
    List<Integer> myList = myScore.division.getList();
    Set<Integer> mySet = new HashSet<>();
    final int measure = myScore.measure();
    final int measure_width = measure * ticks_unit;
    Rectangle myRectangle = abstractPlugin.jViewport_getViewRect();
    final int start = Math.floorDiv(myRectangle.x, measure_width) * measure_width + ticks_unit / 2;
    final int right = myRectangle.x + myRectangle.width;
    int p2y = ivory_zero - ivory_unit * myClef.helperLines.last() + 1;
    int p1y = ivory_zero - ivory_unit * myClef.helperLines.first() - 1;
    for (int c1 : IntRange.positive(myList.size())) {
      int hei = Math.max(0, ivory_unit - c1 - 1);
      for (int ticks = 0; ticks < measure; ticks += myList.get(c1))
        if (mySet.add(ticks)) {
          int pix = start;
          while (pix < right) {
            myGraphics.drawLine(pix + ticks * ticks_unit, p2y, pix + ticks * ticks_unit, p2y + hei);
            myGraphics.drawLine(pix + ticks * ticks_unit, p1y, pix + ticks * ticks_unit, p1y - hei);
            pix += measure_width;
          }
        }
    }
  }

  public void renderVariations(Graphics myGraphics, int ticks, Set<Relation> mySet) {
    int pix = ticks * ticks_unit;
    boolean myBoolean = mySet.stream().filter(myRelation -> myRelation.link.equals(Link.LIVE)).findAny().isPresent();
    if (myBoolean)
      for (Relation myRelation : mySet) {
        boolean myL = myRelation.link == Link.LIVE;
        boolean myH = myRelation.link == Link.HOLD;
        if (myL || myH) {
          int piy = pitch2pixel(myRelation.integer0);
          int piw = myL ? ticks_unit / 2 : 0;
          myGraphics.setColor(myL ? variation_live : variation_hold);
          myGraphics.drawLine(pix + piw + 1, piy, pix + piw + ticks_unit / 2 - 2, piy);
        }
      }
  }

  protected int pitch2pixel(int pitch) {
    Tone myNote = scoreModel.myScore.keySignature.dodecatonicScale().getTone(pitch);
    return ivory_zero - myNote.ivory().ivory() * ivory_unit - myNote.diatoneAlter().alter().delta() * ivory_unit / 2;
  }

  public void renderPitchFilter(Graphics myGraphics, int ticks, int pitch) {
    int ivory = scoreModel.myScore.keySignature.dodecatonicScale().getIvory(pitch).ivory();
    Point myPoint = getPoint(ticks, ivory);
    Polygon myPolygon = ModernRender.getHeadPolygon(ivory_unit, myPoint.x, myPoint.y);
    myGraphics.setColor(ColorUtil.alpha064(Color.WHITE));
    myGraphics.fillPolygon(myPolygon);
    renderLedgerLines(myGraphics, getStaffClef(), ticks, ivory); // TODO use AbstractRender.drawLedgerLines...
    myGraphics.setColor(Color.darkGray);
    myGraphics.drawPolygon(myPolygon);
  }

  /** for notes far outside of the 5 lines
   * 
   * @param myGraphics
   * @param myClef
   * @param ticks
   * @param ivory */
  void renderLedgerLines(Graphics myGraphics, Clef myClef, int ticks, int ivory) { // TODO TPF redundant to AbstractRender.drawLedgerLines...
    if (ivory <= myClef.ivory_helperline_lower || myClef.ivory_helperline_upper <= ivory) {
      int wid = getLineWidth();
      int ofy = ivory_zero - wid + 1;
      int ciy = ofy - ivory * ivory_unit;
      int put = ivory_unit * 2;
      int cix = ticks * ticks_unit + 1;
      int cjx = ticks * ticks_unit + ticks_unit - 1;
      myGraphics.setColor(getMeasureColor());
      if (ivory <= myClef.ivory_helperline_lower)
        for (int cjy = ofy - myClef.ivory_helperline_lower * ivory_unit; cjy <= ciy; cjy += put)
          myGraphics.fillRect(cix, cjy, cjx - cix, wid);
      else if (myClef.ivory_helperline_upper <= ivory)
        for (int cjy = ofy - myClef.ivory_helperline_upper * ivory_unit; ciy <= cjy; cjy -= put)
          myGraphics.fillRect(cix, cjy, cjx - cix, wid);
    }
  }
}
