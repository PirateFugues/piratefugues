// code by jph
package tpf.gui.eng;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import ch.alpine.sonata.Alter;
import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Stem;
import sys.gui.GlyphLayout2;
import tpf.ThePirateFugues;
import tpf.gui.ColorUtil;
import tpf.gui.ttf.NotationFont;

/** class that limits the notation fonts to the specific needs of {@link ThePirateFugues} */
final class FontRender extends AbstractRender {
  private static final float accidScale = 0.8f;
  // ---
  final NotationFont notationFont;
  final Font font;
  final Font fontAccid;
  final Map<HeadType, String> noteMap;
  Map<HeadType, Rectangle2D> headBounds = new EnumMap<>(HeadType.class);
  Map<String, Rectangle2D> accidBoundMap = new HashMap<>();
  Rectangle2D dynamicsBound = new Rectangle2D.Double();

  FontRender(NotationFont notationFont, RenderAttributes renderAttributes) {
    this.notationFont = notationFont;
    float size = notationFont.getSizeForNotehead(renderAttributes.ivory_unit * 2);
    font = notationFont.withSize(size);
    fontAccid = notationFont.withSize(size * accidScale);
    switch (renderAttributes.noteFlavor) {
    case MODERN:
      noteMap = notationFont.modern_noteheads;
      break;
    case MENSUR:
    default:
      noteMap = notationFont.mensur_noteheads;
      break;
    }
    // ---
    for (HeadType headType : HeadType.values())
      headBounds.put(headType, GlyphLayout2.getBounds(font, noteMap.get(headType)));
    // ---
    for (Alter alter : Alter.values())
      putAccidBounds(notationFont.getAccidental(alter));
    putAccidBounds(notationFont.neutral);
    // ---
    for (Dynamic dynamics : Dynamic.values())
      dynamicsBound = dynamicsBound.createUnion( //
          GlyphLayout2.getBounds(font, notationFont.getDynamicsString(dynamics)));
    // ---
    // for (String myString : myLilyFont.myOrnamentMap.values())
    // myOrnamentBound = myOrnamentBound.createUnion(myLilyFont.getBounds(myFont, myString));
  }

  private void putAccidBounds(String string) {
    accidBoundMap.put(string, GlyphLayout2.getBounds(fontAccid, string));
  }

  @Override
  protected Rectangle2D getBounds(RenderAttributes renderAttributes, HeadType headType) {
    Rectangle2D rectangle2D = headBounds.get(headType);
    double wid = rectangle2D.getWidth();
    return new Rectangle2D.Double(-0.5 * wid, rectangle2D.getY(), //
        wid, rectangle2D.getHeight()); // myHeadBound[s];
  }

  @Override
  public Shape protected_paintHead(Graphics2D graphics, RenderAttributes renderAttributes) {
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    int quarter = renderAttributes.quarter;
    Font prev = graphics.getFont();
    graphics.setFont(font);
    // ---
    HeadType headType = HeadType.of(note.ticks(), quarter);
    double pix = point.getX() - 0.5 * headBounds.get(headType).getWidth();
    graphics.drawString(noteMap.get(headType), (float) pix, (float) point.getY());
    // ---
    graphics.setFont(fontAccid);
    drawAccid(graphics, renderAttributes);
    // ---
    graphics.setFont(prev);
    return null;
  }

  private void drawAccid(Graphics2D graphics, RenderAttributes renderAttributes) {
    int ivory_unit = renderAttributes.ivory_unit;
    Point2D point = renderAttributes.point2D;
    Note note = renderAttributes.note;
    NoteFlavor noteFlavor = renderAttributes.noteFlavor;
    KeySignature keySignature = renderAttributes.keySignature;
    Stem stem = renderAttributes.stem;
    // ---
    if (!keySignature.diatonicScale().containsExact(note.tone().diatoneAlter())) {
      String string = notationFont.getAccidental(note.tone().diatoneAlter().alter());
      if (string.isEmpty())
        string = notationFont.neutral;
      // ---
      Rectangle2D rectangle2D = accidBoundMap.get(string);
      double pix = noteFlavor.equals(NoteFlavor.MODERN) ? //
          point.getX() - 0.5 * rectangle2D.getWidth() : point.getX() - rectangle2D.getWidth() - 1; // mensur
      double piy = stem.equals(Stem.UP) ? //
          (point.getY() - ivory_unit - rectangle2D.getMaxY() - 1) : (point.getY() + ivory_unit - rectangle2D.getY() + 1);
      // ---
      // Paint myPaint = myGraphics.getPaint();
      // myGraphics.setColor(Color.white);
      // myGraphics.drawString(myString, (float) pix - 1, (float) piy - 1);
      // myGraphics.setPaint(myPaint);
      graphics.drawString(string, (float) pix, (float) piy);
    }
  }

  @Override
  public Shape paintOrnament(Graphics2D graphics, RenderAttributes renderAttributes) {
    Ornament ornament = renderAttributes.ornament;
    if (notationFont.canRender(ornament)) {
      int ivory_unit = renderAttributes.ivory_unit;
      int ticks = renderAttributes.ticks;
      int ticks_unit = renderAttributes.ticks_unit;
      int height = renderAttributes.height;
      Point2D point = renderAttributes.point2D;
      int stemHeight = renderAttributes.stemHeight;
      Stem stem = renderAttributes.stem;
      Clef clef = renderAttributes.clef;
      Font myPrev = graphics.getFont();
      graphics.setFont(font);
      graphics.setColor(ColorUtil.withAlpha( //
          renderAttributes.ornament_canConvert ? ColorUtil.GLOBAL.styleColor : new Color(128, 32, 32), 178));
      String string = notationFont.getGlyph(ornament, stem.equals(Stem.UP));
      Rectangle2D rectangle2D = GlyphLayout2.getBounds(font, string);
      // ---
      double piy = point.getY() - //
          stem.signature() * (stemHeight + 2) * ivory_unit - //
          rectangle2D.getHeight() / 2;
      // this does not seem to do anything
      switch (stem) {
      case UP: {
        double top = renderAttributes.locationY(clef.helperLines.last());
        piy = Math.min(Math.max(0, piy), top - rectangle2D.getHeight());
        break;
      }
      case DN: {
        double bot = renderAttributes.locationY(clef.helperLines.first());
        piy = Math.min(Math.max(bot, piy), height - rectangle2D.getHeight());
        break;
      }
      }
      Point2D point2D = new Point2D.Double(ticks * ticks_unit + 1, piy);
      graphics.drawString(string, //
          (float) (point2D.getX() - rectangle2D.getX()), //
          (float) (point2D.getY() - rectangle2D.getY()));
      graphics.setFont(myPrev);
      return new Rectangle2D.Double( //
          point2D.getX(), point2D.getY(), //
          rectangle2D.getWidth(), //
          rectangle2D.getHeight());
    }
    return super.paintOrnament(graphics, renderAttributes);
  }

  @Override
  public Shape paintDynamics(Graphics2D graphics, RenderAttributes renderAttributes) {
    int height = renderAttributes.height;
    boolean alignTop = renderAttributes.dynamics_alignTop;
    Dynamic dynamics = renderAttributes.dynamics;
    // ---
    Point2D point2D = new Point2D.Double( //
        renderAttributes.point2D.getX(), //
        alignTop ? height : height - dynamicsBound.getHeight());
    Font prev = graphics.getFont();
    graphics.setFont(font);
    graphics.setColor(ColorUtil.withAlpha(ColorUtil.GLOBAL.styleColor, renderAttributes.dynamics_noHint ? 178 : 64));
    String string = notationFont.getDynamicsString(dynamics);
    graphics.drawString(string, //
        (float) (point2D.getX() - dynamicsBound.getX()), //
        (float) (point2D.getY() - dynamicsBound.getY()));
    graphics.setFont(prev);
    // ---
    return new Rectangle2D.Double( //
        point2D.getX(), //
        point2D.getY(), //
        dynamicsBound.getWidth(), //
        dynamicsBound.getHeight());
  }

  @Override
  protected void drawFlagStem(Graphics2D graphics, RenderAttributes renderAttributes) {
    int flags = renderAttributes.flags;
    Point2D pointTip = renderAttributes.myPointTip;
    // ---
    Font prev = graphics.getFont();
    graphics.setFont(font);
    String string = "";
    switch (renderAttributes.noteFlavor) {
    case MODERN:
      string = renderAttributes.stem.equals(Stem.UP) ? notationFont.modern_flagup.get(flags) : notationFont.modern_flagdn.get(flags);
      break;
    case MENSUR:
      string = renderAttributes.stem.equals(Stem.UP) ? notationFont.mensur_flagup.get(flags) : notationFont.mensur_flagdn.get(flags);
      break;
    }
    // + 1 is based on best practice!?
    graphics.drawString(string, (float) pointTip.getX() + 1, (float) pointTip.getY());
    graphics.setFont(prev);
  }
}

public class FontNotation extends AbstractNotation {
  final NotationFont notationFont;

  public FontNotation(NotationFont notationFont) {
    this.notationFont = notationFont;
  }

  @Override
  public AbstractRender supplyRender(RenderAttributes renderAttributes) {
    return new FontRender(notationFont, renderAttributes);
  }

  @Override
  public String toString() {
    return notationFont.toString();
  }
}
