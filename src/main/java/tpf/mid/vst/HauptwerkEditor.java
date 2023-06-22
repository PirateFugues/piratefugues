// code by jph
package tpf.mid.vst;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import eng.gui.ComponentFactory;
import eng.mid.MidiLive;

public class HauptwerkEditor extends VirtualStudioEditor {
  private static final int displayStops = 16;
  private static final int nrpn_channel_default = 1; // not sure: nrpn channel should vary!?
  // ---
  final HauptwerkOrgan hauptwerkOrgan;
  final JTextField jTextFieldRemark = new JTextField();

  HauptwerkEditor(HauptwerkOrgan hauptwerkOrgan) {
    super(hauptwerkOrgan);
    this.hauptwerkOrgan = hauptwerkOrgan;
    // ---
    {
      jToolBar.addSeparator();
      JTextField jTextField = new JTextField("2001");
      jTextField.setPreferredSize(new Dimension(80, 28));
      ActionListener actionListener = new ActionListener() {
        boolean toggle;

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
          toggle ^= true;
          try {
            int nrpn = Integer.parseInt(jTextField.getText());
            int value = toggle ? 0x7f : 0;
            MidiLive.sendNrpnAndData(nrpn_channel_default, nrpn, value);
            System.out.println(String.format("send %d %d", nrpn, value));
          } catch (Exception exception) {
            System.out.println(exception.getMessage());
          }
        }
      };
      jTextField.addActionListener(actionListener);
      jToolBar.add(jTextField);
    }
    {
      int channels = hauptwerkOrgan.maxChannels();
      JPanel jPanel = new JPanel(new GridLayout(1, channels));
      hauptwerkOrgan.map.entrySet().forEach(myEntry -> {
        ChannelEditor channelEditor = new ChannelEditor(myEntry.getValue());
        jPanel.add(channelEditor.jPanel);
      });
      JScrollPane jScrollPane = new JScrollPane(jPanel);
      container.add("Center", jScrollPane);
    }
    {
      JToolBar jToolBar = ComponentFactory.createJToolBar();
      {
        JToggleButton jToggleButton = new JToggleButton();
        jToggleButton.setFocusable(false);
        jToggleButton.setIcon(ComponentFactory.getIcon("icon.ok-.png"));
        jToggleButton.setToolTipText("check, if the use of this organ is recommended");
        jToggleButton.setSelected(hauptwerkOrgan.approved);
        jToggleButton.setPreferredSize(new Dimension(28, 28));
        jToggleButton.addActionListener(myActionEvent -> hauptwerkOrgan.approved ^= true);
        jToolBar.add(jToggleButton);
      }
      jToolBar.addSeparator();
      {
        jTextFieldRemark.setPreferredSize(new Dimension(300, 28));
        jTextFieldRemark.setToolTipText("remark");
        jTextFieldRemark.setText(hauptwerkOrgan.remark);
        jTextFieldRemark.addFocusListener(new FocusAdapter() {
          @Override
          public void focusLost(FocusEvent focusEvent) {
            hauptwerkOrgan.remark = jTextFieldRemark.getText().trim();
          }
        });
        jToolBar.add(jTextFieldRemark);
      }
      container.add("South", jToolBar);
    }
  }

  @Override
  Dimension getSize() {
    return new Dimension( //
        hauptwerkOrgan.maxChannels() * 180 + 20 + 16, //
        displayStops * ChannelEditor.rowheight + 64 + 28);
  }

  @Override
  void protected_shutdown() {
    hauptwerkOrgan.remark = jTextFieldRemark.getText().trim();
  }

  public static void main(String[] args) {
    String string;
    string = "Forcalquier";
    // myString = "Velesovo";
    // myString = "Litomysl";
    // myString = "Roquemaure 1690";
    // myString = "Silbermann 1722";
    // myString = "Dutch Harmonium";
    // string = "Monaster";
    // HauptwerkEditor myHauptwerkEditor = new HauptwerkEditor();
    VirtualStudioEditor.showNonBlocking(VirtualStudios.fromString(string).orElse(VirtualStudios.getDefault()));
  }
}
