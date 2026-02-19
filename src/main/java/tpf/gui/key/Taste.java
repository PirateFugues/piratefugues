// code by jph
package tpf.gui.key;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Tone;

public abstract class Taste {
  public final Tone myTone;
  public boolean isPressed = false;
  public boolean allowLive = true;
  public boolean allowHold = true;
  @Deprecated
  public Color myColorOverride = null;
  public Character myCharacter;
  // ---
  private final int ivory_offset;
  public Rectangle rectangle = new Rectangle(); // public only for robot

  public final boolean canPress() {
    return allowLive || allowHold;
  }

  public Taste(Tone tone, Ivory ivory) {
    this.myTone = tone;
    ivory_offset = tone.ivory().ivory() - ivory.ivory();
  }

  public abstract Rectangle getRectangle(int beg, int width_white, int height);

  public abstract Color getColor(boolean myBoolean);

  public abstract void drawChar(Graphics2D myGraphics, int pix);

  public void draw(Graphics2D graphics, int total, Dimension dimension) {
    int beg = (ivory_offset + 0) * dimension.width / total;
    int end = (ivory_offset + 1) * dimension.width / total;
    rectangle = getRectangle(beg, end - beg, dimension.height);
    if (myColorOverride != null || isPressed || (!isPressed && allowLive) || !canPress()) {
      graphics.setColor(myColorOverride == null ? getColor(canPress()) : myColorOverride);
      graphics.fill3DRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height, !isPressed);
    } else {
      /** 1) Due to the condition isPressed || (!isPressed && allowLive)
       * above, here we have the guarantee that allowLive == false.
       * 2) Due to the condition !canPress()
       * we have the guarantee that allowHold == true. */
      // if (allowLive && allowHold) {
      // myGraphics.setColor(getColor(canPress()));
      // myGraphics.fill3DRect(myRectangle.x, myRectangle.y, myRectangle.width, myRectangle.height, true);
      // throw new RuntimeException("didn't think this could happen");
      // } else
      // if (allowLive) {
      // myGraphics.setColor(getColor(canPress()));
      // myGraphics.draw3DRect(myRectangle.x, myRectangle.y, myRectangle.width, myRectangle.height, true);
      // myGraphics.setPaint(new GradientPaint(0, 0, getColor(false), 0, 50, getColor(true)));
      // myGraphics.fillRect(myRectangle.x, myRectangle.y, myRectangle.width, myRectangle.height);
      // throw new RuntimeException("didn't think this could happen");
      // } else
      // if (allowHold) {
      graphics.setColor(getColor(canPress()));
      graphics.draw3DRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height, true);
      graphics.setPaint(new GradientPaint(0, rectangle.height - 50, getColor(true), 0, rectangle.height, getColor(false)));
      graphics.fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
      // }
    }
    // ---
    if (myCharacter != null) {
      FontMetrics fontMetrics = graphics.getFontMetrics();
      String string = myCharacter.toString();
      int pix = rectangle.x + (rectangle.width - fontMetrics.stringWidth(string)) / 2;
      drawChar(graphics, pix);
    }
    if (Natur.fromPitch(myTone.pitch()).equals(Natur.C)) {
      graphics.setColor(Color.DARK_GRAY);
      FontMetrics fontMetrics = graphics.getFontMetrics();
      String string = myTone.toString();
      int pix = rectangle.x + (rectangle.width - fontMetrics.stringWidth(string)) / 2;
      graphics.drawString(string, pix, rectangle.y + rectangle.height);
    }
  }

  public int getCenterX() {
    return rectangle.x + rectangle.width / 2;
  }

  public boolean contains(Point point) {
    return rectangle.contains(point);
  }
}
