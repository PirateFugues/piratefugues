// code by jph
package sys.gui;

import java.awt.Color;
import java.awt.Container;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import ch.alpine.tensor.img.ColorDataLists;
import sys.col.HueFromColor;
import sys.col.HuePalette;

class PalettePreview {
  private final JFrame jFrame = new JFrame();
  private final ChangeListener changeListener = new ChangeListener() {
    @Override
    public void stateChanged(ChangeEvent changeEvent) {
      for (int count = 0; count < huePalette.length(); ++count) {
        Color color = huePalette.getColor(count, jSliderS.getValue() / 255., jSliderV.getValue() / 255., 1);
        HueFromColor hue = HueFromColor.of(color);
        jLabels.get(count).setText(hue.toFriendlyString() + " " + Math.round(hue.hue * 360));
        jLabels.get(count).setBackground(color);
      }
    }
  };
  private final HuePalette huePalette;
  private final List<JLabel> jLabels = new ArrayList<>();
  private final JSlider jSliderS = new JSlider(0, 255, 255); // 142 saturate
  private final JSlider jSliderV = new JSlider(0, 255, 255); // bright

  public PalettePreview(HuePalette huePalette) {
    this.huePalette = huePalette;
    jFrame.setResizable(false);
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jFrame.setTitle(getClass().getSimpleName());
    // ---
    Container container = jFrame.getContentPane();
    final int rows = huePalette.length() + 2;
    container.setLayout(new GridLayout(rows, 1));
    {
      jSliderS.addChangeListener(changeListener);
      jSliderS.setToolTipText("saturation");
      container.add(jSliderS);
    }
    {
      jSliderV.addChangeListener(changeListener);
      jSliderV.setToolTipText("value");
      container.add(jSliderV);
    }
    for (int count = 0; count < huePalette.length(); ++count) {
      JLabel jLabel = new JLabel();
      jLabel.setOpaque(true);
      container.add(jLabel);
      jLabels.add(jLabel);
    }
    jFrame.setBounds( //
        200, 100, //
        280, rows * 28 + 40);
    changeListener.stateChanged(null);
  }

  public static void main(String[] args) {
    HuePalette huePalette = HuePalette.of(ColorDataLists._097.cyclic());
    PalettePreview palettePreview = new PalettePreview(huePalette);
    palettePreview.jFrame.setVisible(true);
  }
}
