// code by jph
package tpf.gui.row;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import sys.gui.MouseUtil;
import tpf.syn.ins.Instruction;

public abstract class InstructionControl implements MouseListener, LazyMouseListener, MouseMotionListener, MouseWheelListener {
  /** only needed for getTicksFromPoint */
  final TickedRow tickedRow;

  public InstructionControl(TickedRow tickedRow) {
    this.tickedRow = tickedRow;
    tickedRow.jComponent.addMouseListener(this);
    tickedRow.jComponent.addMouseMotionListener(this);
    new LazyMouse(this).addListenersTo(tickedRow.jComponent);
    tickedRow.jComponent.addMouseWheelListener(this);
  }

  private Instruction instructionPressed = Instruction.NONE;
  private int mousePressedButton = 0;
  private int mouse_store = -1;

  abstract void setInstruction(int mouse_ticks, Instruction instruction);

  abstract Instruction getInstruction(int mouse_ticks);

  abstract void setInstructionWithCtrl(int delta);

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    int mouse_ticks = tickedRow.getTicksFromPoint(mouseEvent.getPoint());
    mousePressedButton = mouseEvent.getButton();
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      setInstruction(mouse_ticks, instructionPressed);
      break;
    }
  }

  @Override
  public final void mouseClicked(MouseEvent mouseEvent) {
    // this has to be empty!
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = tickedRow.getTicksFromPoint(mouseEvent.getPoint());
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON3:
      setInstruction(mouse_ticks, Instruction.NONE);
      break;
    }
  }

  @Override
  public final void mouseReleased(MouseEvent mouseEvent) {
    mouse_store = -1;
  }

  @Override
  public final void mouseDragged(MouseEvent mouseEvent) {
    // block override
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    int mouse_ticks = tickedRow.getTicksFromPoint(mouseEvent.getPoint());
    if (mouse_store != mouse_ticks) {
      mouse_store = mouse_ticks;
      switch (mousePressedButton) {
      case MouseEvent.BUTTON1:
        setInstruction(mouse_ticks, instructionPressed);
        break;
      case MouseEvent.BUTTON3:
        setInstruction(mouse_ticks, Instruction.NONE);
        break;
      }
    }
  }

  @Override
  public final void mouseMoved(MouseEvent mouseEvent) {
    // block override
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
    final int mouse_ticks = tickedRow.getTicksFromPoint(mouseWheelEvent.getPoint());
    boolean isCtrl = MouseUtil.withCtrl(mouseWheelEvent);
    if (isCtrl) {
      setInstructionWithCtrl(-mouseWheelEvent.getWheelRotation());
    } else {
      instructionPressed = getInstruction(mouse_ticks).increment(mouseWheelEvent.getWheelRotation());
      setInstruction(mouse_ticks, instructionPressed);
    }
  }

  @Override
  public final void mouseEntered(MouseEvent mouseEvent) {
    // block override
  }

  @Override
  public final void mouseExited(MouseEvent mouseEvent) {
    // block override
  }
}
