// code by jph
package tpf.gui.eng;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Stem;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.num.Numerator;
import sys.gui.GlyphLayout2;
import tpf.gui.ColorUtil;
import tpf.gui.DynamicIcon;
import tpf.gui.OrnamentIcon;

public abstract class AbstractRender {
  private static final float[] paint_fractions = { 0.0f, 1.0f };

  // private GlyphLayout myGlyphLayout = new GlyphLayout();
  protected Rectangle2D getBounds(Font font, String string) {
    return GlyphLayout2.getBounds(font, string);
  }

  protected abstract Shape protected_paintHead(Graphics2D graphics, RenderAttributes renderAttributes);

  public final Shape paintHead(Graphics2D graphics, RenderAttributes renderAttributes) {
    drawLedgerLines(graphics, renderAttributes);
    // ---
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    int quarter = renderAttributes.quarter;
    int ivory_unit = renderAttributes.ivory_unit;
    Stem stem = renderAttributes.stem;
    // ---
    Color[] colors = renderAttributes.getColors();
    // quite insane workaround
    if (point.getX() < Short.MAX_VALUE - 32)
      graphics.setPaint(new RadialGradientPaint(point, ivory_unit * 2, paint_fractions, colors));
    else
      graphics.setColor(colors[1]);
    Shape shape = protected_paintHead(graphics, renderAttributes);
    {
      int whole = quarter * 4;
      Scalar fraction = Rational.of(note.ticks(), whole);
      double pfy = point.getY() + (1 - stem.signature() * 3) * ivory_unit;
      graphics.setColor(renderAttributes.colorDarker);
      int num = Numerator.intValueExact(fraction);
      if (num == 3) {
        int end = (int) Math.round(ivory_unit * ModernRender.fac[0]);
        graphics.drawString(".", //
            (float) (point.getX() + ivory_unit * 2), //
            (float) (point.getY() + end - 1));
      } else //
      if (1 < num && 2 * whole != note.ticks())
        graphics.drawString(fraction.toString(), //
            (float) (point.getX() + (note.ticks() - 3) * renderAttributes.ticks_unit / 2), //
            (float) (pfy));
    }
    return shape;
  }

  private static void drawLedgerLines(Graphics2D graphics, RenderAttributes renderAttributes) {
    int ivory_unit = renderAttributes.ivory_unit;
    int ivory_zero = renderAttributes.ivory_zero;
    int ticks_unit = renderAttributes.ticks_unit;
    int ticks = renderAttributes.ticks;
    Note note = renderAttributes.note;
    int ivory_note = note.tone().ivory().ivory();
    Clef clef = renderAttributes.clef;
    // ---
    List<Integer> list = new LinkedList<>();
    for (int ivory = clef.ivory_helperline_lower; ivory_note <= ivory; ivory -= 2)
      list.add(ivory);
    for (int ivory = clef.ivory_helperline_upper; ivory_note >= ivory; ivory += 2)
      list.add(ivory);
    // ---
    graphics.setColor(renderAttributes.colorMeasure);
    // ---
    // code redundant to StaffRow::staffMeasureLines
    double width = renderAttributes.measureLineWidth();
    double back = (width - 1) / 2;
    for (int ivory : list) {
      int cix = ticks * ticks_unit + 1;
      double piy = ivory_zero - ivory_unit * ivory - back;
      graphics.fill( //
          new Rectangle2D.Double(cix, piy, ticks_unit - 2, width));
    }
  }

  protected abstract Rectangle2D getBounds(RenderAttributes myRenderAttributes, HeadType myHeadType);

  /** fall-back
   * 
   * @param graphics
   * @param renderAttributes
   * @return */
  public Shape paintOrnament(Graphics2D graphics, RenderAttributes renderAttributes) {
    int ivory_unit = renderAttributes.ivory_unit;
    int height = renderAttributes.height;
    Point2D point = renderAttributes.point2D;
    int stemHeight = renderAttributes.stemHeight;
    Stem stem = renderAttributes.stem;
    Clef clef = renderAttributes.clef;
    Dimension dimension = Ornament.getDimension(renderAttributes.zoom);
    // ---
    int ticks = renderAttributes.ticks;
    int ticks_unit = renderAttributes.ticks_unit;
    Ornament ornament = renderAttributes.ornament;
    // ---
    double piy = point.getY() - //
        stem.signature() * (stemHeight + 2) * ivory_unit - //
        dimension.height / 2;
    switch (stem) {
    case UP: {
      double top = renderAttributes.locationY(clef.helperLines.last());
      piy = Math.min(Math.max(0, piy), top - dimension.height);
      break;
    }
    case DN: {
      double bot = renderAttributes.locationY(clef.helperLines.first());
      piy = Math.min(Math.max(bot, piy), height - dimension.height);
      break;
    }
    }
    Rectangle2D rectangle2D = new Rectangle2D.Double( //
        ticks * ticks_unit + 1, piy, dimension.width, dimension.height);
    // ---
    if (!renderAttributes.ornament_canConvert) {
      graphics.setColor(ColorUtil.alpha064(Color.RED));
      graphics.fill(rectangle2D);
    }
    // ---
    graphics.drawImage(OrnamentIcon.MAP.get(ornament).getLightIcon(stem), //
        (int) Math.round(rectangle2D.getX()), //
        (int) Math.round(piy), //
        dimension.width, dimension.height, renderAttributes.imageObserver);
    return rectangle2D;
  }

  /** fall-back
   * 
   * @param graphics
   * @param renderAttributes
   * @return */
  public Shape paintDynamics(Graphics2D graphics, RenderAttributes renderAttributes) {
    int height = renderAttributes.height;
    Dynamic dynamics = renderAttributes.dynamics;
    boolean alignTop = renderAttributes.dynamics_alignTop;
    Dimension dimension = dynamics_getDimension(renderAttributes.zoom);
    // ---
    Point2D point = new Point2D.Double( //
        renderAttributes.point2D.getX(), //
        alignTop ? height : height - dimension.height);
    DynamicIcon dynamicsIcon = DynamicIcon.MAP.get(dynamics);
    Image image = renderAttributes.dynamics_noHint ? dynamicsIcon.lightIcon : dynamicsIcon.faintIcon;
    graphics.drawImage(image, (int) point.getX(), (int) point.getY(), //
        dimension.width, dimension.height, renderAttributes.imageObserver);
    return new Rectangle2D.Double( //
        point.getX(), point.getY(), dimension.width, dimension.height);
  }

  protected abstract void drawFlagStem(Graphics2D graphics, RenderAttributes renderAttributes);

  /** image icons are 50x28 unscaled
   * 
   * @param zoom
   * @return */
  public static Dimension dynamics_getDimension(int zoom) {
    int height = (28 - 12) + zoom * 3;
    return new Dimension((int) Math.round(height * 50 / 28.), height);
  }
}
