// code by jph
package tpf.mid.vst;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.WindowBounds;
import eng.gui.ComponentFactory;
import tpf.cfg.LocalStatic;

abstract class VirtualStudioEditor {
  // BEGIN: manage the editors
  private static final Map<VirtualStudio, VirtualStudioEditor> MAP = new HashMap<>();

  static final void showNonBlocking(VirtualStudio virtualStudio) {
    if (!MAP.containsKey(virtualStudio)) {
      VirtualStudioEditor virtualStudioEditor = virtualStudio.createEditor();
      if (virtualStudioEditor == null) {
        JOptionPane.showMessageDialog(null, //
            virtualStudio.toString() + "\nonly has default settings.", //
            "Not configurable.", JOptionPane.INFORMATION_MESSAGE);
      } else {
        MAP.put(virtualStudio, virtualStudioEditor);
        virtualStudioEditor.jDialog.addWindowListener(new WindowAdapter() {
          @Override
          public void windowClosed(WindowEvent myWindowEvent) {
            MAP.remove(virtualStudio);
          }
        });
        virtualStudioEditor.setVisible();
      }
    }
    if (MAP.containsKey(virtualStudio)) {
      VirtualStudioEditor virtualStudioEditor = MAP.get(virtualStudio);
      virtualStudioEditor.jDialog.requestFocus();
    }
  }

  // END: manage the editors
  // ==============================================
  // ---
  final VirtualStudio virtualStudio;
  private JDialog jDialog;
  final Container container;
  final JToolBar jToolBar = ComponentFactory.createJToolBar();

  VirtualStudioEditor(VirtualStudio virtualStudio) {
    this.virtualStudio = virtualStudio;
    jDialog = new JDialog(null, Dialog.ModalityType.MODELESS);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/cogs.png").getImage()); // icon.cog.png
    jDialog.setResizable(false);
    jDialog.setTitle(getClass().getSimpleName() + ": " + virtualStudio.toString());
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent windowEvent) {
        shutdown();
      }
    });
    container = jDialog.getContentPane();
    container.setLayout(new BorderLayout());
    container.add("North", jToolBar);
    jToolBar.add(new JLabel(virtualStudio.imageIcon));
    jToolBar.addSeparator();
    // {
    // myJToolBar.add(new JLabel("Midi Out:"));
    // mySpinnerLabel = new SpinnerLabel<>();
    // mySpinnerLabel.setList(MidiOut.instance.getMidiDeviceInfo());
    // mySpinnerLabel.addToComponent(myJToolBar, new Dimension(200, 28), "midi out");
    // myJToolBar.addSeparator();
    // }
    {
      JButton jButton = ComponentFactory.getJButton("icon.fsv.png", "store settings to disk");
      jButton.addActionListener(myActionEvent -> virtualStudio.manifest());
      jToolBar.add(jButton);
    }
    // for (MidiDevice.Info myMidiDeviceInfo : ) {
  }

  abstract Dimension getSize();

  void setVisible() {
    WindowBounds.persistent(jDialog, LocalStatic.resourceLocator().properties("bounds.vse"));
    jDialog.setSize(getSize());
    jDialog.setVisible(true);
  }

  void protected_shutdown() {
    // empty by default
  }

  final void shutdown() {
    protected_shutdown();
    jDialog.dispose();
  }
}
