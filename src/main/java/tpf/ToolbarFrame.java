// code by jph
package tpf;

import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.awt.WindowClosed;
import eng.gui.ComponentFactory;
import sys.gui.WindowAncestor;
import tpf.cfg.LocalStatic;

abstract class ToolbarFrame {
  final JFrame jFrame = new JFrame(getClass().getSimpleName());
  final JToolBar jToolBar = ComponentFactory.createJToolBar();
  final JButton jButtonExit = ComponentFactory.getJButton("icon.red.png", "terminate " + getClass().getSimpleName());

  ToolbarFrame() {
    jFrame.setUndecorated(true);
    jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    jFrame.setContentPane(jToolBar);
    WindowAncestor.movesBy(jToolBar);
    WindowBounds.persistent(jFrame, LocalStatic.resourceLocator().properties("bounds." + getClass().getSimpleName()));
    jFrame.setSize(new Dimension(getWidth(), 56 + 2));
    jButtonExit.addActionListener(actionEvent -> jFrame.dispose());
    WindowClosed.runs(jFrame, this::shutdown);
  }

  abstract int getWidth();

  private final void shutdown() {
    protected_shutdown();
  }

  abstract void protected_shutdown();

  void createColumn(JComponent top, JComponent bottom) {
    JPanel myJPanel = new JPanel(new GridLayout(2, 1));
    myJPanel.setOpaque(false);
    myJPanel.add(top);
    myJPanel.add(bottom);
    jToolBar.add(myJPanel);
  }
}
