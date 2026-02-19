// code by jph
package tpf.gui.key;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Tone;

public class WhiteTaste extends Taste {
  private static final Color quietColor = new Color(255, 255, 255, 128); // either blackish or whiteish
  private static final Color nogoColor = new Color(255, 128, 128, 128);

  // private static final Color charColor = new Color(160, 160, 160, 255);
  public WhiteTaste(Tone tone, Ivory ivory) {
    super(tone, ivory);
  }

  @Override
  public Rectangle getRectangle(int beg, int width_white, int height) {
    return new Rectangle(beg, -1, width_white - 1, height);
  }

  @Override
  public Color getColor(boolean myBoolean) {
    return myBoolean ? quietColor : nogoColor;
  }

  @Override
  public void drawChar(Graphics2D graphics, int pix) {
    graphics.setColor(Color.GRAY);
    graphics.drawString(myCharacter.toString(), pix, (int) Math.round(rectangle.height * BlackTaste.bw_height) + 20);
  }
}
