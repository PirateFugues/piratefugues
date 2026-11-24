// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import ch.alpine.bridge.col.HuePalette;

abstract class SpinnerButton {
  public final JButton jButton = new JButton();
  private int value = 0;
  public final int max;

  public SpinnerButton(final int max) {
    this.max = max;
    jButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent myActionEvent) {
        ++value;
        value %= max;
        jButton.setBackground(getBackgroundColor());
        action(value);
      }
    });
    jButton.setBackground(getBackgroundColor());
  }

  public Color getBackgroundColor() {
    return 0 == value ? null : HuePalette.LUMA.getColor(value - 1);
  }

  public void setValue(int value) {
    this.value = value;
    jButton.setBackground(getBackgroundColor());
  }

  public abstract void action(int value);
}
