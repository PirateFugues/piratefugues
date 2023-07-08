package tpf.gui.win;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Objects;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.util.SlimFieldsEditor;
import ch.alpine.bridge.swing.LookAndFeels;
import tpf.cfg.LocalStatic;
import tpf.dat.Tag;

public class SoloistWindow {
  private final JFrame jFrame = new JFrame();
  private final SoloistParam soloistParam = new SoloistParam();
  private int page = 0;
  private Tag tag = null;
  private BufferedImage bufferedImage = null;
  private final JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      Dimension dimension = jComponent.getSize();
      graphics.setColor(Color.WHITE);
      graphics.fillRect(0, 0, dimension.width / 2, dimension.height / 2);
      if (Objects.nonNull(bufferedImage))
        graphics.drawImage(bufferedImage, 0, 0, jComponent);
    }
  };

  private void updateImage() {
    bufferedImage = soloistParam.image(page);
    jComponent.repaint();
  }

  public SoloistWindow() {
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jComponent.setPreferredSize(new Dimension(1700, 1080));
    updateImage();
    SlimFieldsEditor panelFieldsEditor = new SlimFieldsEditor(soloistParam);
    panelFieldsEditor.addUniversalListener(() -> {
      if (!soloistParam.tag().equals(tag)) {
        tag = soloistParam.tag();
        page = 0;
        updateImage();
      }
      if (soloistParam.page_prev) {
        soloistParam.page_prev = false;
        if (soloistParam.imageFile(page - 1).isFile()) {
          --page;
          updateImage();
        }
      }
      if (soloistParam.page_next) {
        soloistParam.page_next = false;
        if (soloistParam.imageFile(page + 1).isFile()) {
          ++page;
          updateImage();
        }
      }
      if (soloistParam.close)
        jFrame.dispose();
    });
    JPanel jPanel = new JPanel(new BorderLayout());
    jPanel.add(BorderLayout.CENTER, panelFieldsEditor.createJScrollPane());
    jPanel.add(BorderLayout.EAST, jComponent);
    jFrame.setContentPane(jPanel);
    jFrame.setUndecorated(true);
    WindowBounds.persistent(jFrame, LocalStatic.resourceLocator().properties(getClass()));
    jFrame.setSize(new Dimension(1920, 1080));
    jFrame.setVisible(true);
  }

  public static void main(String[] args) {
    LookAndFeels.LIGHT.updateComponentTreeUI();
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.DIALOG, Font.PLAIN, 16);
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    new SoloistWindow();
  }
}
