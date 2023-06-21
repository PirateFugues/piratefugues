// code by jph
package tpf;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.rmi.RemoteException;

import javax.sound.midi.MidiDevice;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import ch.alpine.bridge.io.FileBlock;
import ch.alpine.bridge.ref.util.ReflectionMarkers;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.tensor.ext.HomeDirectory;
import mid.put.DirectMidiPut;
import mid.put.rmi.RemoteMidiPutServer;
import mid.put.rmi.RemoteMidiPutSingleton;
import sys.gui.ComponentFactory;
import tpf.gui.win.MeerkatLabel;
import tpf.mid.gui.MidiIO;
import tpf.mid.gui.MidiMenu;

// TODO TPF when server is restarted, then client is not notified but becomes invalid...
public class MidiGui extends ToolbarFrame {
  final JToggleButton jToggleButtonMidiOut = ComponentFactory.getJToggleButton( //
      "icon.co0.png", "icon.co1.png", "start/stop midi out server");
  final JToggleButton jToggleButtonPianoteq = ComponentFactory.getJToggleButton( //
      LocalItem.Pianoteq.getIconString(), "icon.pt1.png", "start/stop pianoteq in --headless mode");
  // JToggleButton myJToggleButtonIn = ComponentFactory.getJToggleButton("icon.mi3.png", "in");
  RemoteMidiPutServer remoteMidiOutputServer = null;
  final String keyMidiOut = "MidiOut.isSelected";
  final String keyPianoteq = "Pianoteq.isSelected";
  public JPanel jPanel = new JPanel(new GridLayout(2, 1));
  final int label_width = 60;

  public MidiGui() {
    RemoteMidiPutSingleton.INSTANCE.name();
    // ---
    jFrame.setIconImage(ComponentFactory.getIcon("icon32/midigui.png").getImage());
    // ---
    jToolBar.add(new MeerkatLabel().jLabel);
    jToolBar.addSeparator();
    // ---
    // JToolBar myJToolBarTop = ComponentFactory.getJToolBar(true);
    {
      JPanel jPanel = addPanel();
      {
        JLabel jLabel = new JLabel("MidiOut");
        // myJLabel.setOpaque(false);
        jLabel.setPreferredSize(new Dimension(label_width, 28));
        jPanel.add(jLabel);
      }
      {
        JButton jButton = MidiMenu.createJButton();
        jPanel.add(jButton);
      }
      {
        jToggleButtonMidiOut.addActionListener(actionEvent -> setSelectedMidiOut(jToggleButtonMidiOut.isSelected()));
        jPanel.add(jToggleButtonMidiOut);
        // ---
        System.out.println("contains " + manager.containsKey(keyMidiOut));
        boolean initial = manager.getBoolean(keyMidiOut, false);
        setSelectedMidiOut(initial);
      }
    }
    // ---
    {
      addPanel();
    }
    // ---
    jPanel.setOpaque(false);
    jToolBar.add(jPanel);
    jToolBar.addSeparator();
    createColumn(jButtonExit, new JLabel());
    jFrame.setVisible(true);
  }

  protected JPanel addPanel() {
    JPanel jPanel = new JPanel();
    FlowLayout flowLayout = new FlowLayout(FlowLayout.LEADING); // default gap is 5
    int gap = 0;
    flowLayout.setHgap(gap);
    flowLayout.setVgap(gap);
    jPanel.setLayout(flowLayout);
    jPanel.setOpaque(false);
    this.jPanel.add(jPanel);
    return jPanel;
  }

  private void setSelectedMidiOut(boolean status) {
    jToggleButtonMidiOut.setSelected(status);
    if (status) {
      jToggleButtonMidiOut.setEnabled(false);
      closeServer();
      new Thread(() -> {
        try {
          MidiDevice midiDevice = MidiIO.INSTANCE.midiDeviceInfoAutoCloseable_O.getMidiDevice();
          // System.out.println(myMidiDevice + " open:" + myMidiDevice.isOpen());
          remoteMidiOutputServer = new RemoteMidiPutServer(DirectMidiPut.of(midiDevice));
          System.out.println("server ready...");
          manager.setProperty(keyMidiOut, "" + true);
          manager.manifest();
        } catch (Exception exception) {
          exception.printStackTrace();
          jToggleButtonMidiOut.setSelected(false);
        }
        jToggleButtonMidiOut.setEnabled(true);
      }).start();
    } else {
      closeServer();
      manager.setProperty(keyMidiOut, "" + false);
      manager.manifest();
    }
  }

  private void closeServer() {
    if (remoteMidiOutputServer != null) {
      try {
        remoteMidiOutputServer.close();
        remoteMidiOutputServer = null;
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    }
  }

  @Override
  public int getWidth() {
    return 240 + 30;
  }

  @Override
  public void protected_shutdown() {
    closeServer();
    // ---
    Rectangle rectangle = jFrame.getBounds();
    manager.setProperty("Bounds", rectangle.x + " " + rectangle.y + " " + rectangle.width + " " + rectangle.height);
    manager.manifest();
    jFrame.dispose();
  }

  public static void main(String[] args) throws RemoteException {
    if (FileBlock.of(HomeDirectory.file(), MidiGui.class.getSimpleName(), true))
      return;
    ReflectionMarkers.INSTANCE.enableDebugPrint();
    LookAndFeels.LIGHT.updateComponentTreeUI();
    new MidiGui();
  }
}
