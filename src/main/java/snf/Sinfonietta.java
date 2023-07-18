package snf;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseEvent;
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
import sys.mat.IntRange;
import tpf.cfg.LocalStatic;
import tpf.cfg.TpfLocal;

public class Sinfonietta implements LazyMouseListener {
  private static final int MARGIN_TOP = 32;
  private static final int WIDTH = 1920;
  private static final int HEIGHT = 1080 - MARGIN_TOP;
  // ---
  private final JFrame jFrame = new JFrame();
  private final SinfoniettaParam soloistParam = new SinfoniettaParam();
  private PagesContainer pagesContainer = soloistParam.createPagesContainer();
  private String previous_piece = "";
  private final JSplitPane jSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
  boolean showMenu = false;
  private final JComponent editorPane;
  private final SinfoniettaComponent soloistComponent = new SinfoniettaComponent();
  private final Timer timer = new Timer();
  private final TimerTask timerTask = new TimerTask() {
    @Override
    public void run() {
      int delta = showMenu ? 35 : -50;
      int prev = jSplitPane.getDividerLocation();
      int next = IntRange.closed(0, 700).clip(prev + delta);
      if (prev != next) {
        jSplitPane.setDividerLocation(next);
        if (next == 0) {
          soloistComponent.allButtons().forEach(c -> c.setVisible(true));
        }
      }
    }
  };

  public Sinfonietta() {
    WindowClosed.runs(jFrame, timer::cancel);
    WindowClosed.runs(jFrame, () -> {
      if (Objects.nonNull(playalong))
        playalong.stop();
    });
    WindowClosed.runs(jFrame, TpfLocal.INSTANCE::shutdownMidiPut);
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    soloistComponent.set(pagesContainer);
    new LazyMouse(this).addListenersTo(soloistComponent);
    PanelFieldsEditor panelFieldsEditor = PanelFieldsEditor.single(soloistParam);
    panelFieldsEditor.addUniversalListener(() -> {
      if (soloistParam.configuration) {
        soloistParam.configuration = false;
        PagesConfigure.show(soloistComponent, soloistParam.piece, pagesContainer.loadScore());
      }
      if (soloistParam.show) {
        soloistParam.show = false;
        showMenu = false;
      }
      if (!soloistParam.piece.equals(previous_piece)) {
        previous_piece = soloistParam.piece;
        pagesContainer = soloistParam.createPagesContainer();
        soloistComponent.set(pagesContainer);
      }
    });
    {
      editorPane = panelFieldsEditor.createJScrollPane();
      JPanel jPanel = new JPanel(new BorderLayout());
      jPanel.add(BorderLayout.CENTER, editorPane);
      {
        JPanel jPanel2 = new JPanel(new GridLayout(2, 1));
        {
          JButton jButton = new JButton("settings");
          FieldsEditorParam.GLOBAL.minSize(jButton);
//          jButton.addActionListener(l -> jFrame.dispose());
          jPanel2.add(jButton);
        }
        {
          JButton jButton = new JButton("exit");
          FieldsEditorParam.GLOBAL.minSize(jButton);
          jButton.addActionListener(l -> jFrame.dispose());
          jPanel2.add(jButton);
        }
        jPanel.add(BorderLayout.SOUTH, jPanel2);
      }
      jSplitPane.add(jPanel);
    }
    jSplitPane.add(soloistComponent);
    jSplitPane.setContinuousLayout(false);
    jSplitPane.setDividerSize(0);
    jSplitPane.setDividerLocation(0);
    {
      soloistComponent.jButtonMenu.addActionListener(e -> {
        soloistComponent.allButtons().forEach(c -> c.setVisible(false));
        showMenu = true;
      });
      soloistComponent.jButtonPlay.addActionListener(e -> togglePlay());
      soloistComponent.jButtonExit.addActionListener(e -> jFrame.dispose());
    }
    jFrame.setContentPane(jSplitPane);
    timer.schedule(timerTask, 50, 50);
    jFrame.setUndecorated(true);
    WindowBounds.persistent(jFrame, LocalStatic.resourceLocator().properties(getClass()));
    jFrame.setSize(new Dimension(WIDTH, HEIGHT));
    jFrame.setUndecorated(true);
    jFrame.setVisible(true);
  }

  private Playalong playalong = null;

  public void togglePlay() {
    if (Objects.isNull(playalong) || !TpfLocal.INSTANCE.getMidiPut().isRunning())
      try {
        if (Objects.nonNull(playalong))
          playalong.stop();
        // ---
        playalong = new Playalong(soloistParam.piece, pagesContainer.loadScore()) {
          @Override
          public void setPage(int _page) {
            if (pagesContainer.setPage(_page))
              soloistComponent.repaint();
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
    if (showMenu)
      showMenu = false;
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
    // MidiPut midiPut = TpfLocal.INSTANCE.getMidiPut();
    new Sinfonietta();
  }
}
