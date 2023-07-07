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
import sys.gui.WindowAncestor;
import tpf.cfg.LocalStatic;
import tpf.gui.ComponentFactory;

abstract class ToolbarFrame {
  final JFrame jFrame = new JFrame(getClass().getSimpleName());
  final JToolBar jToolBar = ComponentFactory.createJToolBar();
  final JButton jButtonExit = ComponentFactory.createJButton("icon.red.png", "terminate " + getClass().getSimpleName());

  ToolbarFrame() {
    jFrame.setUndecorated(true);
    jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    jFrame.setContentPane(jToolBar);
    WindowAncestor.movesBy(jToolBar);
    WindowBounds.persistent(jFrame, LocalStatic.resourceLocator().properties("bounds." + getClass().getSimpleName()));
    jFrame.setSize(new Dimension(getWidth(), 56 + 2));
    jButtonExit.addActionListener(actionEvent -> {
      System.out.println("jFrame.dispose");
      jFrame.dispose();
    });
    WindowClosed.runs(jFrame, this::shutdown);
  }

  abstract int getWidth();

  abstract void shutdown();

  void createColumn(JComponent top, JComponent bottom) {
    JPanel jPanel = new JPanel(new GridLayout(2, 1));
    jPanel.setOpaque(false);
    jPanel.add(top);
    jPanel.add(bottom);
    jToolBar.add(jPanel);
  }
}
