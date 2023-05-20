// code by jph
package tpf;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.ScreenInsets;
import ch.alpine.bridge.awt.ScreenRectangle;
import sys.Manager;
import sys.gui.ComponentFactory;
import sys.gui.WindowAncestor;

abstract class ToolbarFrame {
  // ObjProp: 1 window bounds
  Manager manager = Local.getInstance().getUserManager(getClass());
  JFrame jFrame = new JFrame(getClass().getSimpleName());
  JToolBar jToolBar = ComponentFactory.getJToolBar(false);
  JButton jButtonExit = ComponentFactory.getJButton("icon.red.png", "terminate " + getClass().getSimpleName());

  ToolbarFrame() {
    jFrame.setUndecorated(true);
    jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    jFrame.setContentPane(jToolBar);
    WindowAncestor.movesBy(jToolBar);
    Insets myInsets = ScreenInsets.of(0, 0);
    Dimension myDimension = new Dimension(getWidth(), 56 + 2);
    try {
      List<Integer> myList = manager.getListInteger("Bounds", Arrays.asList(100, 100, myDimension.width, myDimension.height));
      jFrame.setBounds(new ScreenRectangle().allVisible(myList.get(0), myList.get(1), myDimension.width, myDimension.height));
    } catch (Exception myException) {
      jFrame.setBounds(new Rectangle(myInsets.left, myInsets.top, myDimension.width, myDimension.height));
    }
    jButtonExit.setBackground(Color.gray);
    jFrame.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent myWindowEvent) {
        shutdown();
      }
    });
    jButtonExit.addActionListener(myActionEvent -> shutdown());
  }

  abstract int getWidth();

  private final void shutdown() {
    Rectangle myRectangle = jFrame.getBounds();
    manager.setProperty("Bounds", myRectangle.x + " " + myRectangle.y + " " + myRectangle.width + " " + myRectangle.height);
    jFrame.dispose();
    // ---
    protected_shutdown();
    manager.manifest();
    System.exit(0);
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
