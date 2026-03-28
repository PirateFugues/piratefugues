// code by jph
package tpf.plg.key;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.Map.Entry;

import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Relation;
import tpf.gui.ColorUtil;
import tpf.gui.key.Taste;
import tpf.mid.gui.PcPitcher;

public class KeyboardRow extends TastaturRow {
  Taste tastePressed = null;
  PcPitcher pcPitcher = new PcPitcher(-4, 3);

  public KeyboardRow(Ivory ivoryBeg, Ivory ivoryEnd) {
    super(ivoryBeg, ivoryEnd);
    updateTasteCharacters();
  }

  @Override
  protected void render(Graphics2D graphics) {
    // PerformanceNode.push("renderKeyb");
    renderTastatur(graphics, jComponent_getSize());
    // ---
    graphics.setColor(ColorUtil.alpha128(Color.blue));
    for (Relation relation : keyboardModel.joint) {
      Taste deTaste = null;
      Taste adTaste = null;
      switch (relation.link) {
      case HOLD:
        deTaste = adTaste = tasteMap.get(relation.integer0);
        if (deTaste != null && adTaste != null)
          renderJump(graphics, deTaste, adTaste);
        break;
      case LIVE:
        adTaste = tasteMap.get(relation.integer0);
        if (adTaste != null)
          renderLive(graphics, adTaste);
        break;
      case KILL:
        deTaste = tasteMap.get(relation.integer0);
        if (deTaste != null)
          renderKill(graphics, deTaste);
        break;
      case JUMP:
        deTaste = tasteMap.get(relation.integer0);
        adTaste = tasteMap.get(relation.integer0 + relation.integer1);
        if (deTaste != null && adTaste != null)
          renderJump(graphics, deTaste, adTaste);
        break;
      default:
      }
    }
    // PerformanceNode.pop();
  }

  private static void renderKill(Graphics2D graphics, Taste deTaste) {
    int pix = deTaste.getCenterX();
    int piy = 20;
    graphics.drawOval(pix - 2, piy - 2, 3, 3);
  }

  private static void renderLive(Graphics2D graphics, Taste adTaste) {
    int pix = adTaste.getCenterX();
    int piy = 40;
    graphics.fillOval(pix - 2, piy - 2, 4, 4);
  }

  private static void renderJump(Graphics2D graphics, Taste deTaste, Taste adTaste) {
    int dePitch = deTaste.myTone.pitch();
    int adPitch = adTaste.myTone.pitch();
    if (dePitch == adPitch) {
      int pix = deTaste.getCenterX();
      int piy = 20;
      int pjx = adTaste.getCenterX();
      int pjy = 40;
      graphics.drawLine(pix, piy, pjx, pjy);
    } else if (adPitch < dePitch) {
      int pix = adTaste.getCenterX();
      int piy = 20;
      int pjx = deTaste.getCenterX();
      int pjy = 60;
      graphics.drawArc(pix, piy, 2 * (pjx - pix), pjy - piy, 90, 90);
    } else {
      int pix = deTaste.getCenterX();
      int piy = 20;
      int pjx = adTaste.getCenterX();
      int pjy = 60;
      graphics.drawArc(pix - (pjx - pix), piy, 2 * (pjx - pix), pjy - piy, 0, 90);
    }
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 80 + zoom * 12;
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      tastePressed = getTasteOver(mouseEvent.getPoint());
      if (tastePressed != null)
        keyboardModel.attemptPress(new Link[] { Link.LIVE, Link.HOLD }, tastePressed.myTone.pitch());
    }
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      liftTastePressed();
    }
  }

  @Override
  public void mouseEntered_protected(MouseEvent mouseEvent) {
    jComponent.setCursor(new Cursor(Cursor.HAND_CURSOR));
  }

  @Override
  public void mouseExited(MouseEvent mouseEvent) {
    jComponent.setCursor(null); // equivalent to new Cursor(Cursor.DEFAULT_CURSOR)
    liftTastePressed();
  }

  private void liftTastePressed() {
    if (tastePressed != null) {
      keyboardModel.attemptLift(tastePressed.myTone.pitch());
      tastePressed = null;
    }
  }

  @Override
  public void keyPressed(KeyEvent keyEvent) {
    if (keyEvent.getModifiersEx() == 0) { // for instance, no note for ctrl + w, or ctrl + '='
      Integer myPitch = pcPitcher.fromKeyCode(keyEvent.getKeyCode());
      if (myPitch != null) {
        setCursorOver(myPitch);
        keyboardModel.attemptPress(new Link[] { Link.LIVE, Link.HOLD }, myPitch);
      } else {
        switch (keyEvent.getKeyCode()) {
        case 8: // backspace
          keyboardModel.backwards();
          break;
        }
      }
    } else {
      if ((keyEvent.getModifiersEx() & InputEvent.SHIFT_DOWN_MASK) == InputEvent.SHIFT_DOWN_MASK) {
        if (pcPitcher.shiftKeyCode(keyEvent.getKeyCode())) {
          updateTasteCharacters();
          keyboardModel.fireChange();
        }
        // System.out.println("modif " + myKeyEvent.getModifiersEx() + " - " + myKeyEvent.getKeyCode());
      }
    }
  }

  @Override
  public void keyReleased(KeyEvent keyEvent) {
    if (keyEvent.getModifiersEx() == 0) {
      Integer pitch = pcPitcher.fromKeyCode(keyEvent.getKeyCode());
      if (pitch != null)
        keyboardModel.attemptLift(pitch);
    }
  }

  public Robot setCursorOver(int pitch) {
    if (jComponent.isVisible()) {
      Point point = jComponent.getLocationOnScreen();
      if (tasteMap.containsKey(pitch))
        try {
          Taste taste = tasteMap.get(pitch);
          Rectangle rectangle = taste.rectangle;
          Robot robot = new Robot();
          robot.mouseMove(point.x + taste.getCenterX(), point.y + rectangle.height - 10);
          return robot;
        } catch (Exception exception) {
          exception.printStackTrace();
        }
    }
    return null;
  }

  private void updateTasteCharacters() {
    for (Entry<Integer, Taste> entry : tasteMap.entrySet())
      entry.getValue().myCharacter = pcPitcher.getCharFrom(entry.getKey());
  }
}
