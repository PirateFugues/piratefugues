// code by jph
package tpf.mid.vst;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.swing.SpinnerLabel;
import sys.col.Colors;

public class VirtualStudioChooser {
  static final int spinner_width = 160;
  static final Color approvedColor = new Color(0, 128, 0);
  public JPanel jPanel = new JPanel(new GridLayout(2, 1));
  JLabel jLabel = new JLabel() {
    @Override
    protected void paintComponent(Graphics graphics) {
      Dimension dimension = getSize();
      graphics.setColor(Colors.BACKGROUND_1);
      graphics.fillRect(0, 0, dimension.width, dimension.height);
      super.paintComponent(graphics);
    }
  };
  public SpinnerLabel<VirtualStudio> spinnerLabel = SpinnerLabel.of(VirtualStudios.values());
  JLabel description = new JLabel();
  JLabel subtext = new JLabel();
  private final int gap;

  private void updateGui() {
    VirtualStudio virtualStudio = spinnerLabel.getValue();
    jLabel.setIcon(virtualStudio.lightIcon);
    description.setForeground(virtualStudio.isApproved() ? approvedColor : Color.gray);
    description.setText(virtualStudio.getShortDescription());
    subtext.setText(virtualStudio.getRemark());
  }

  protected JPanel addPanel() {
    JPanel jPanel = new JPanel();
    FlowLayout flowLayout = new FlowLayout(FlowLayout.LEADING);
    flowLayout.setHgap(gap);
    flowLayout.setVgap(gap);
    jPanel.setLayout(flowLayout);
    jPanel.setOpaque(false);
    this.jPanel.add(jPanel);
    return jPanel;
  }

  public VirtualStudioChooser(int gap) {
    this.gap = gap;
    jPanel.setOpaque(false);
    {
      JPanel jPanel = addPanel();
      {
        jLabel.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel.setPreferredSize(VirtualStudio.iconDimension);
        jLabel.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent myMouseEvent) {
            VirtualStudio virtualStudio = spinnerLabel.getValue();
            jLabel.setIcon(virtualStudio.imageIcon);
            jLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
          }

          @Override
          public void mouseExited(MouseEvent myMouseEvent) {
            VirtualStudio virtualStudio = spinnerLabel.getValue();
            jLabel.setIcon(virtualStudio.lightIcon);
            jLabel.setCursor(null);
          }
        });
        jLabel.setToolTipText("click to configure virtual studio");
        new LazyMouse(mouseEvent -> VirtualStudioEditor.showNonBlocking(spinnerLabel.getValue())).addListenersTo(jLabel);
        jPanel.add(jLabel);
      }
      // ---
      {
        spinnerLabel.setMenuEnabled(false);
        spinnerLabel.addSpinnerListener(myType -> updateGui());
        // spinnerLabel.setList(VirtualStudios.values());
        spinnerLabel.addToComponentReduced(jPanel, new Dimension(spinner_width, 28), "instrument selector");
        // ---
        new LazyMouse(new LazyMouseListener() {
          @Override
          public void lazyClicked(MouseEvent myMouseEvent) {
            VirtualStudioMenu virtualStudioMenu = new VirtualStudioMenu() {
              @Override
              public void action(VirtualStudio virtualStudio) {
                setSelected(virtualStudio);
                spinnerLabel.reportToAll();
              }
            };
            virtualStudioMenu.south(jLabel, spinnerLabel.getValue());
          }
        }).addListenersTo(spinnerLabel);
      }
    }
    {
      JPanel jPanel = addPanel();
      {
        JPanel rows = new JPanel(new GridLayout(2, 1));
        rows.setPreferredSize(new Dimension(VirtualStudio.iconDimension.width + spinner_width + gap * 4, 28)); // + 28
        rows.setOpaque(false);
        rows.add(description);
        rows.add(subtext);
        description.setForeground(Color.gray);
        subtext.setForeground(Color.gray);
        jPanel.add(rows);
      }
    }
  }

  /** has to be called for initialization
   * 
   * @param virtualStudio */
  public void setSelected(VirtualStudio virtualStudio) {
    spinnerLabel.setValue(virtualStudio);
    updateGui();
  }
}
