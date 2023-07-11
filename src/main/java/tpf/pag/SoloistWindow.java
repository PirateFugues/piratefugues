package tpf.pag;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Iterator;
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
import ch.alpine.bridge.swing.LookAndFeels;
import eng.Voice;
import eng.scr.Score;
import eng.seq.MidiCompiler;
import eng.seq.PostponedSequence;
import mid.VoiceGroup;
import mid.put.rmi.RuntimeMidiPut;
import sys.mat.IntRange;
import tpf.cfg.LocalStatic;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class SoloistWindow implements LazyMouseListener {
  private static final int MARGIN_TOP = 32;
  private static final int MARGIN_TURN = 350;
  // ---
  private final JFrame jFrame = new JFrame();
  private final SoloistParam soloistParam = new SoloistParam();
  private int page = 0;
  private Tag previous_tag = null;
  private final JSplitPane jSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
  boolean showMenu = false;
  private final JComponent editorPane;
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
    bufferedImage = soloistParam.image(page);
    jComponent.repaint();
  }

  public SoloistWindow() {
    WindowClosed.runs(jFrame, timer::cancel);
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jComponent.setPreferredSize(new Dimension(1800, 1080 - MARGIN_TOP));
    updateImage();
    new LazyMouse(this).addListenersTo(jComponent);
    PanelFieldsEditor panelFieldsEditor = PanelFieldsEditor.single(soloistParam);
    panelFieldsEditor.addUniversalListener(() -> {
      if (soloistParam.configuration) {
        soloistParam.configuration = false;
        new PagesConfigure(jComponent, soloistParam.tag()).show();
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
    jFrame.setSize(new Dimension(1920, 1080 - MARGIN_TOP));
    jFrame.setUndecorated(true);
    jFrame.setVisible(true);
  }

  public Score load() {
    Tag tag = soloistParam.tag();
    Score score = TagIO.read(tag);
    PagesParam pagesParam = PagesConfigure.pagesParam(tag);
    score.bpm = pagesParam.bpm();
    Iterator<Voice> iterator = score.voices.iterator();
    while (iterator.hasNext()) {
      Voice voice = iterator.next();
      if (VoiceGroup.PIANO.isMember(voice.midiInstrument))
        iterator.remove();
    }
    System.out.println("voices = " + score.voices());
    return score;
  }

  public void toggle() {
    if (RuntimeMidiPut.INSTANCE.getMidiPut().isRunning()) {
      System.out.println("stop");
      RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
    } else {
      System.out.println("play");
      Score score = load();
      PostponedSequence postponedSequence = new PostponedSequence(score, score.voices);
      MidiCompiler.playMidiSequence(postponedSequence);
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    if (showMenu) {
      showMenu = false;
    } else {
      Point point = mouseEvent.getPoint();
      if (point.x < MARGIN_TURN) {
        if (soloistParam.imageFile(page - 1).isFile()) {
          --page;
          updateImage();
        }
      } else //
      if (1980 - MARGIN_TURN < point.x) {
        if (soloistParam.imageFile(page + 1).isFile()) {
          ++page;
          updateImage();
        }
      } else //
        // System.out.println(point.x);
        showMenu = true;
    }
  }

  public static void main(String[] args) {
    LookAndFeels.INTELLI_J.updateComponentTreeUI();
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.DIALOG, Font.PLAIN, 28);
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    FieldsEditorParam.GLOBAL.componentMinSize_override = true;
    FieldsEditorParam.GLOBAL.componentMinSize = 50;
    new SoloistWindow();
  }
}
