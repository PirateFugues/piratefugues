// code by jph
package tpf.gui.dat;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

import eng.gui.ComponentFactory;
import sys.col.Colors;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;

public class MusedataBox {
  static final ImageIcon nulicon = ComponentFactory.ICON_NULL;
  public final JComboBox<Musedata> jComboBox = new JComboBox<>();
  private List<Musedata> musedatas = new ArrayList<>();
  private List<JLabel> jLabels = new ArrayList<>();
  public static final int width = 200;
  public static final int space = 2;

  public MusedataBox() {
    jComboBox.setMaximumRowCount(30);
    Musedatas.allValues().forEach(musedata -> {
      appendJPanel(musedata);
      jComboBox.addItem(musedata);
    });
    jComboBox.setRenderer(new ListCellRenderer<Musedata>() {
      @Override
      public Component getListCellRendererComponent( //
          JList<? extends Musedata> jList, Musedata musedata, int index, boolean isSelected, boolean cellHasFocus) {
        boolean isMain = index < 0;
        if (isMain)
          index = musedatas.indexOf(musedata);
        int vgap = isMain ? space + 1 : space;
        JPanel jPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, space, vgap));
        JLabel jLabel = jLabels.get(index);
        jPanel.add(jLabel);
        jPanel.setToolTipText(jLabel.getToolTipText());
        if (isSelected)
          jPanel.setBackground(Colors.selection);
        jPanel.setPreferredSize(new Dimension(width, 16 + space * 2));
        return jPanel;
      }
    });
  }

  private void appendJPanel(Musedata musedata) {
    musedatas.add(musedata);
    Composer composer = TpfLocal.INSTANCE.composers.of(musedata);
    JLabel jLabel = new JLabel(musedata.toString().replace('_', ' '), composer == null ? nulicon : composer.getImageIcon(), SwingConstants.LEFT);
    jLabel.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
    jLabel.setToolTipText(musedata.getDescription(null)); // this alone has no effect
    jLabels.add(jLabel);
  }
}
