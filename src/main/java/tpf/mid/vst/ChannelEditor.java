// code by jph
package tpf.mid.vst;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import ch.alpine.bridge.swing.SpinnerLabel;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.mid.MidiLive;
import sys.mat.IntRange;
import tpf.cfg.TpfLocal;
import tpf.gui.ComponentFactory;

class ChannelEditor {
  /** Roquemaure 1690 has 22 stops in channel 1 */
  private static final int maxstops = 98; // 22;
  static final int rowheight = 22;
  // ---
  final HauptwerkChannel hauptwerkChannel;
  int nrpnbase;
  final JPanel jPanel = new JPanel(new BorderLayout());
  private JPanel rows = new JPanel(new GridLayout(maxstops, 1));
  private List<JTextField> list = new LinkedList<>();
  private List<SpinnerLabel<Dynamic>> collection = new LinkedList<>();

  ChannelEditor(HauptwerkChannel hauptwerkChannel) {
    this.hauptwerkChannel = hauptwerkChannel;
    int channel = hauptwerkChannel.channel;
    nrpnbase = 2000 + 100 * channel + 1;
    for (int stop : IntRange.positive(maxstops)) {
      JPanel column = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
      column.setBackground(Color.lightGray);
      final int nrpn = nrpnbase + stop;
      {
        JToggleButton jToggleButton = ComponentFactory.createJToggleButton();
        jToggleButton.setHorizontalAlignment(SwingConstants.RIGHT);
        jToggleButton.setPreferredSize(new Dimension(20, rowheight - 2));
        jToggleButton.setText("" + (stop + 1));
        jToggleButton.addActionListener(m -> {
          try {
            int value = jToggleButton.isSelected() ? 0x7f : 0;
            new MidiLive(TpfLocal.INSTANCE.getMidiPut()).sendNrpnAndData(1, nrpn, value); // TODO TPF nrpn channel should come from elsewhere
          } catch (Exception exception) {
            throw new RuntimeException(exception);
          }
        });
        column.add(jToggleButton);
      }
      {
        JTextField jTextField = new JTextField();
        SpinnerLabel<Dynamic> spinnerLabel = SpinnerLabel.of(Dynamic.values());
        spinnerLabel.addSpinnerListener(type -> updateData());
        jTextField.addKeyListener(new KeyAdapter() {
          @Override
          public void keyReleased(KeyEvent keyEvent) {
            cleanGui();
            updateData();
          }
        });
        jTextField.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        jTextField.setBorder(null);
        jTextField.setPreferredSize(new Dimension(120, rowheight - 2));
        list.add(jTextField);
        column.add(jTextField);
        spinnerLabel.setVisible(false);
        spinnerLabel.setValue(Dynamic.MF);
        collection.add(spinnerLabel);
        spinnerLabel.addToComponent(column, "dynamics");
      }
      rows.add(column);
    }
    jPanel.add("Center", rows);
    registerGui();
    updateGui();
  }

  void registerGui() {
    for (Entry<String, Integer> entry : hauptwerkChannel.stops.entrySet()) {
      int index = entry.getValue() - nrpnbase;
      if (0 <= index && index < list.size()) {
        String string = entry.getKey();
        Dynamic dynamics = hauptwerkChannel.getDynamics(string);
        if (dynamics != null) {
          list.get(index).setText(string);
          SpinnerLabel<Dynamic> spinnerLabel = collection.get(index);
          spinnerLabel.setValue(dynamics);
        } else {
          System.out.println("dynamics null for " + string);
        }
      }
    }
  }

  void cleanGui() {
    for (JTextField jTextField : list) {
      String string = jTextField.getText();
      String replac = string.replace(" ", "");
      if (!string.equals(replac))
        jTextField.setText(replac);
    }
    updateGui();
  }

  void updateGui() {
    Set<String> set = new HashSet<>();
    for (int index : IntRange.positive(maxstops)) {
      JTextField jTextField = list.get(index);
      String string = jTextField.getText();
      boolean myBoolean = !string.isEmpty();
      jTextField.setBackground(myBoolean ? Color.WHITE : new Color(240, 240, 240));
      if (myBoolean && !set.add(string)) {
        jTextField.setBackground(new Color(240, 140, 140));
        jTextField.setToolTipText("duplicate");
      } else
        jTextField.setToolTipText(null);
      SpinnerLabel<Dynamic> spinnerLabel = collection.get(index);
      spinnerLabel.setVisible(myBoolean);
    }
  }

  void updateData() {
    hauptwerkChannel.clear();
    // ---
    for (int index : IntRange.positive(maxstops)) {
      int nrpn = nrpnbase + index;
      String string = list.get(index).getText().trim();
      Dynamic dynamics = collection.get(index).getValue();
      if (!string.isEmpty()) {
        hauptwerkChannel.stops.put(string, nrpn);
        hauptwerkChannel.map.get(dynamics).add(string);
      }
    }
  }
}
