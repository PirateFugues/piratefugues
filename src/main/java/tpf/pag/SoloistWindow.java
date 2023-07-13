package tpf.pag;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.util.PanelFieldsEditor;
import ch.alpine.bridge.swing.CheckBoxIcon;
import ch.alpine.bridge.swing.LookAndFeels;
import mid.put.MidiPut;
import mid.put.rmi.RuntimeMidiPut;
import sys.mat.IntRange;
import tpf.cfg.LocalStatic;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class SoloistWindow implements LazyMouseListener {
  private static final int MARGIN_TOP = 32;
  private static final int WIDTH = 1920;
  private static final int HEIGHT = 1080 - MARGIN_TOP;
  private static final int MARGIN_TURN = 350;
  // ---
  private final MidiPut midiPut;
  private final JFrame jFrame = new JFrame();
  private final SoloistParam soloistParam = new SoloistParam();
  private int page = 0;
  private Tag previous_tag = null;
  private final JSplitPane jSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
  boolean showMenu = false;
  private final JComponent editorPane;
  private BufferedImage bufferedImage = null;
  private final JComponent jComponent = new JComponent() {
    int repaint_count = 0;

    @Override
    protected void paintComponent(Graphics graphics) {
      Dimension dimension = jComponent.getSize();
      graphics.setColor(Color.WHITE);
      graphics.fillRect(0, 0, dimension.width / 2, dimension.height / 2);
      if (Objects.nonNull(bufferedImage))
        graphics.drawImage(bufferedImage, 0, 0, jComponent);
      ++repaint_count;
      graphics.setColor(Color.GRAY);
      graphics.drawString("" + repaint_count, 0, 12);
    }
  };
  private final Timer timer = new Timer();
  private final TimerTask timerTask = new TimerTask() {
    @Override
    public void run() {
      int delta = showMenu ? 35 : -50;
      int prev = jSplitPane.getDividerLocation();
      int next = IntRange.closed(0, 400).clip(prev + delta);
      if (prev != next)
        jSplitPane.setDividerLocation(next);
    }
  };

  private void updateImage() {
    bufferedImage = Pages.image(soloistParam.tag(), page);
    jComponent.repaint();
  }

  public SoloistWindow(MidiPut midiPut) {
    this.midiPut = midiPut;
    WindowClosed.runs(jFrame, timer::cancel);
    WindowClosed.runs(jFrame, () -> {
      if (Objects.nonNull(playalong))
        playalong.stop();
    });
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    updateImage();
    new LazyMouse(this).addListenersTo(jComponent);
    PanelFieldsEditor panelFieldsEditor = PanelFieldsEditor.single(soloistParam);
    panelFieldsEditor.addUniversalListener(() -> {
      if (soloistParam.configuration) {
        soloistParam.configuration = false;
        Tag tag = soloistParam.tag();
        new PagesConfigure(jComponent, tag, TagIO.read(tag)).show();
      }
      if (soloistParam.play) {
        soloistParam.play = false;
        toggle();
      }
      if (!soloistParam.tag().equals(previous_tag)) {
        previous_tag = soloistParam.tag();
        page = 0;
        updateImage();
      }
    });
    {
      editorPane = panelFieldsEditor.createJScrollPane();
      JPanel jPanel = new JPanel(new BorderLayout());
      jPanel.add(BorderLayout.CENTER, editorPane);
      {
        JButton jButton = new JButton("exit");
        FieldsEditorParam.GLOBAL.minSize(jButton);
        jButton.addActionListener(l -> jFrame.dispose());
        jPanel.add(BorderLayout.SOUTH, jButton);
      }
      jSplitPane.add(jPanel);
    }
    jSplitPane.add(jComponent);
    jSplitPane.setContinuousLayout(false);
    jSplitPane.setDividerSize(0);
    jSplitPane.setDividerLocation(0);
    jFrame.setContentPane(jSplitPane);
    timer.schedule(timerTask, 50, 50);
    jFrame.setUndecorated(true);
    WindowBounds.persistent(jFrame, LocalStatic.resourceLocator().properties(getClass()));
    jFrame.setSize(new Dimension(WIDTH, HEIGHT));
    jFrame.setUndecorated(true);
    jFrame.setVisible(true);
  }

  private Playalong playalong = null;

  public void toggle() {
    if (Objects.isNull(playalong) || !midiPut.isRunning())
      try {
        if (Objects.nonNull(playalong))
          playalong.stop();
        // ---
        playalong = new Playalong(soloistParam.tag(), midiPut) {
          @Override
          public void setPage(int _page) {
            if (page != _page) {
              page = _page;
              updateImage();
            }
          }
        };
        timer.schedule(playalong.timerTask, 50, 50);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    else {
      playalong.stop();
      playalong = null;
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    if (showMenu) {
      showMenu = false;
    } else {
      Point point = mouseEvent.getPoint();
      if (point.x < MARGIN_TURN) {
        if (Pages.imageFile(soloistParam.tag(), page - 1).isFile()) {
          --page;
          updateImage();
        }
      } else //
      if (WIDTH - MARGIN_TURN < point.x) {
        if (Pages.imageFile(soloistParam.tag(), page + 1).isFile()) {
          ++page;
          updateImage();
        }
      } else //
      if (point.y < HEIGHT / 2) {
        showMenu = true;
      } else {
        toggle();
      }
    }
  }

  public static void main(String[] args) {
    LookAndFeels.INTELLI_J.updateComponentTreeUI();
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.DIALOG, Font.PLAIN, 28);
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    FieldsEditorParam.GLOBAL.componentMinSize_override = true;
    FieldsEditorParam.GLOBAL.componentMinSize = 50;
    FieldsEditorParam.GLOBAL.checkBoxParam.override = true;
    FieldsEditorParam.GLOBAL.checkBoxParam.icon = CheckBoxIcon.BALLIT;
    FieldsEditorParam.GLOBAL.checkBoxParam.size = 36;
    MidiPut midiPut = RuntimeMidiPut.INSTANCE.getMidiPut();
    new SoloistWindow(midiPut);
  }
}
