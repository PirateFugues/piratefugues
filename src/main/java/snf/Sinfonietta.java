package snf;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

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
  private final JSplitPane jSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
  boolean showMenu = false;
  private final SinfoniettaComponent sinfoniettaComponent = new SinfoniettaComponent();
  private final Timer timer = new Timer();
  private final TimerTask timerTask = new TimerTask() {
    @Override
    public void run() {
      int delta = showMenu ? 35 : -50;
      int prev = jSplitPane.getDividerLocation();
      int next = IntRange.closed(0, 200).clip(prev + delta);
      if (prev != next) {
        jSplitPane.setDividerLocation(next);
        if (next == 0) {
          sinfoniettaComponent.allButtons().forEach(c -> c.setVisible(true));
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
    sinfoniettaComponent.set(pagesContainer);
    new LazyMouse(this).addListenersTo(sinfoniettaComponent);
    PanelFieldsEditor panelFieldsEditor = PanelFieldsEditor.single(soloistParam);
    panelFieldsEditor.addUniversalListener(() -> {
      if (!soloistParam.piece.equals(previous_piece)) {
        previous_piece = soloistParam.piece;
        pagesContainer = soloistParam.createPagesContainer();
        sinfoniettaComponent.set(pagesContainer);
      }
    });
    {
      String[] strings = SinfoniettaParam.piece().toArray(String[]::new);
      JList<String> jList = new JList<>(strings);
      jList.setFont(FieldsEditorParam.GLOBAL.textFieldFont);
      jList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      ListSelectionListener l = new ListSelectionListener() {
        @Override
        public void valueChanged(ListSelectionEvent e) {
          // System.out.println(e.getFirstIndex());
          soloistParam.piece = strings[e.getFirstIndex()];
          if (!soloistParam.piece.equals(previous_piece)) {
            previous_piece = soloistParam.piece;
            pagesContainer = soloistParam.createPagesContainer();
            sinfoniettaComponent.set(pagesContainer);
          }
        }
      };
      jList.addListSelectionListener(l);
      jSplitPane.add(new JScrollPane(jList));
      // jSplitPane.add(panelFieldsEditor.getJPanel());
    }
    jSplitPane.add(sinfoniettaComponent);
    jSplitPane.setContinuousLayout(false);
    jSplitPane.setDividerSize(0);
    jSplitPane.setDividerLocation(0);
    {
      sinfoniettaComponent.jButtonMenu.addActionListener(e -> {
        // soloistComponent.allButtons().forEach(c -> c.setVisible(false));
        showMenu = !showMenu;
      });
      sinfoniettaComponent.jButtonConf.addActionListener(e -> PagesConfigure.show(sinfoniettaComponent, soloistParam.piece, pagesContainer.loadScore()));
      sinfoniettaComponent.jButtonPlay.addActionListener(e -> togglePlay());
      sinfoniettaComponent.jButtonExit.addActionListener(e -> jFrame.dispose());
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
    if (Objects.isNull(playalong) || //
        !TpfLocal.INSTANCE.getMidiPut().isRunning())
      try {
        showMenu = false;
        stopPlay();
        // ---
        playalong = new Playalong(soloistParam.piece, pagesContainer.loadScore()) {
          @Override
          public void setPage(int _page) {
            if (pagesContainer.setPage(_page))
              sinfoniettaComponent.repaint();
          }
        };
        timer.schedule(playalong.timerTask, 50, 50);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    else
      stopPlay();
    sinfoniettaComponent.allButtons().forEach(c -> c.setVisible(Objects.isNull(playalong)));
  }

  private void stopPlay() {
    if (Objects.nonNull(playalong)) {
      playalong.stop();
      playalong = null;
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    if (showMenu)
      showMenu = false;
    sinfoniettaComponent.allButtons().forEach(c -> c.setVisible(true));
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
