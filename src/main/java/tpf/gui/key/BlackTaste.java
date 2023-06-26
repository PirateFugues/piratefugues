// code by jph
package tpf.gui.key;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import eng.Ivory;
import eng.Tone;

public class BlackTaste extends Taste {
  private static final double bw_width = 2.0 / 3;
  static final double bw_height = 0.6;
  private static final Color quietColor = new Color(160, 160, 160, 255); // either blackish or whiteish
  private static final Color nogoColor = new Color(192 + 16, 96, 96, 255);
  // ---
  final int delta;

  public BlackTaste(Tone tone, Ivory ivory) {
    super(tone, ivory);
    delta = tone.diatoneAlter().alter().delta();
  }

  @Override
  public Rectangle getRectangle(int beg, int width_white, int height) {
    int width_black = (int) Math.round(width_white * bw_width); // Yamaha proportions are best
    return new Rectangle(beg + (0 < delta ? width_white : 0) - width_black / 2 - 1, -1, width_black, (int) Math.round(height * bw_height));
  }

  @Override
  public Color getColor(boolean myBoolean) {
    return myBoolean ? quietColor : nogoColor;
  }

  @Override
  public void drawChar(Graphics2D graphics, int pix) {
    graphics.setColor(Color.darkGray);
    graphics.drawString(myCharacter.toString(), pix, rectangle.height - 10);
  }
}
