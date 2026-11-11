// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.List;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.TreeSet;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.mid.cmp.AudioConfiguration;
import ch.alpine.sonata.utl.ScoreOps;
import tpf.cfg.TpfLocal;
import tpf.eng.mod.AdvAudioModel;
import tpf.eng.sub.AudioSubscriber;
import tpf.gui.ColorUtil;
import tpf.gui.ComponentFactory;
import tpf.gui.MeasureCounter;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;

// ??? facilitate selection of entire measures in public plugin, and improve display
public class SelectionRow extends TickedRow {
  static final ImageIcon icon_play = ComponentFactory.getIcon("icon.ply.png");
  static final ImageIcon icon_quit = ComponentFactory.getIcon("icon.pls.png");
  static final ImageIcon icon_stop = ComponentFactory.getIcon("icon.stp.png");
  static final ImageIcon icon_star = ComponentFactory.getIcon("icon.trm.gif");
  // ---
  public boolean isRunning = false;
  public int ticksRunning;
  public final AdvAudioModel audioModel;
  private AudioSubscriber audioSubscriber = new AudioSubscriber() {
    @Override
    public void playbackStarted(int ticks) {
      isRunning = true;
      ticksRunning = ticks;
      jComponent.repaint();
    }

    @Override
    public void playbackAt(int ticks) {
      ticksRunning = ticks;
      jComponent.repaint();
    }

    @Override
    public void playbackStopped() {
      isRunning = false;
      jComponent.repaint();
    }

    @Override
    public void selectionChanged() {
      jComponent.repaint();
    }
  };

  public SelectionRow(AdvAudioModel audioModel) {
    this.audioModel = audioModel;
    audioModel.scoreModel.playbackScheduler.subscriberList.add(audioSubscriber);
    // ---
    {
      JButton jButton = createSmallButton(ComponentFactory.getIcon("icon.sal.png"), "select all [ctrl+a]");
      jButton.addActionListener(_ -> audioModel.selectAll());
      jPanel.add("East", jButton);
    }
  }

  private Integer lastTicks; // if !=null => drag interval

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    int ticks = getTicksFromPoint(mouseEvent.getPoint());
    if (audioModel.audio_ticks <= ticks && ticks < audioModel.audio_stops)
      lastTicks = ticks;
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    lastTicks = null;
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.PLAY_START);
    if (optional.isPresent()) {
      ShapeObject shapeObject = optional.orElseThrow();
      switch (shapeObject.shapeType) {
      case PLAY_START:
        if (mouseEvent.getButton() == MouseEvent.BUTTON1) {
          AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(scoreModel.myScore.voices);
          scoreModel.audioModel.togglePlay(audioConfiguration);
          return;
        }
        break;
      default:
        break;
      }
    }
    // else
    {
      int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        audioModel.setSelectionStart(mouse_ticks);
        break;
      case MouseEvent.BUTTON2:
        showPopupMenu();
        break;
      case MouseEvent.BUTTON3:
        if (TpfLocal.INSTANCE.getMidiPut().isRunning())
          // if (mouse_ticks != myAudioModel.audio_ticks)
          TpfLocal.INSTANCE.getMidiPut().stopSequencers();
        else
          audioModel.setSelectionEnd(mouse_ticks + 1);
        break;
      }
    }
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    int ticks = getTicksFromPoint(mouseEvent.getPoint());
    if (lastTicks != null && lastTicks != ticks) {
      int tmp = audioModel.audio_ticks;
      int beg = Math.max(0, tmp + ticks - lastTicks);
      audioModel.updateSelection(beg, audioModel.audio_stops + beg - tmp);
      lastTicks = ticks;
    }
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    // consistent with torrent transpose
    if (scoreModel.canEditTorrents())
      scoreModel.transpose(audioModel.audio_ticks, audioModel.audio_stops, -wheelRotation, true);
  }

  @Override
  public void mouseWheelMoved_Ctrl(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    // consistent with torrent transpose
    if (scoreModel.canEditTorrents())
      scoreModel.transpose(audioModel.audio_ticks, audioModel.audio_stops, -wheelRotation, false);
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 14 + zoom * 2;
  }

  private static final NavigableSet<Integer> deltaSet = new TreeSet<>(List.of(1, 2, 4));

  @Override
  protected void renderShapes(Graphics2D graphics) {
    int height = jComponent_getSize().height;
    int icony = (height - 16) / 2;
    int ticks_unit = abstractPlugin.getTicks_unit();
    // ---
    final int start = audioModel.audio_ticks;
    renderMeasureHelper(graphics, ColorUtil.GLOBAL.measureHelperColor);
    graphics.setColor(ColorUtil.alpha064(ColorUtil.GLOBAL.SELECTION));
    graphics.fill3DRect(start * ticks_unit, 0, (audioModel.audio_stops - start) * ticks_unit, height, true);
    graphics.drawImage(icon_stop.getImage(), audioModel.audio_stops * ticks_unit, icony, jComponent);
    Shape shape = new Rectangle(start * ticks_unit, 0, ticks_unit, height);
    addShape(ShapeType.PLAY_START, null, new ScoreEntry(start, -1), shape);
    Image image = isRunning ? icon_quit.getImage() : icon_play.getImage();
    graphics.drawImage(image, start * ticks_unit, icony, jComponent);
    if (isRunning)
      graphics.drawImage(icon_star.getImage(), ticksRunning * ticks_unit, icony, jComponent);
    // BEGIN: measure numbers 0, 4, 8, ... (other sequences such as 0, 2, 4, ... are also possible)
    graphics.setColor(ColorUtil.alpha192(Color.BLACK));
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, height + 3)); // 19
    FontMetrics fontMetrics = graphics.getFontMetrics();
    Rectangle rectangle = abstractPlugin.jViewport_getViewRect();
    int measure = scoreModel.myScore.measure();
    int measure_width = measure * ticks_unit;
    int mlo = Math.floorDiv(rectangle.x, measure_width);
    int mhi = Math.floorDiv(rectangle.x + rectangle.width, measure_width);
    int delta = deltaSet.lower(Math.max(1, rectangle.width / measure_width) + 1);
    // ---
    MeasureCounter measureCounter = scoreModel.getMeasureCounter();
    int piy = fontMetrics.getAscent() - 4;
    for (int count = mlo; count <= mhi; ++count) {
      int num = measureCounter.measureOf(count * measure);
      if (num % delta == 0)
        graphics.drawString(String.format("%d", num), 2 + count * measure_width, piy); // 15
    }
    // END: measure numbers 0, 4, 8, ...
  }

  private static JLabel getJLabel(String string) {
    JLabel jLabel = new JLabel("\u3000\u3000" + string);
    jLabel.setForeground(Color.GRAY);
    return jLabel;
  }

  void showPopupMenu() {
    final int beg = audioModel.audio_ticks;
    final int end = audioModel.audio_stops;
    JPopupMenu jPopupMenu = new JPopupMenu();
    abstractPlugin.completePopupMenu(jPopupMenu, beg, end);
    if (0 < jPopupMenu.getComponentCount()) {
      jPopupMenu.addSeparator();
      jPopupMenu.add(getJLabel(String.format("ticks range from %d to %d", beg, end)));
      jPopupMenu.add(getJLabel(String.format("duration: %.2f sec", scoreModel.myScore.seconds(end - beg))));
      int count = ScoreOps.getNoteEntries(scoreModel.myScore).subMap(ScoreEntry.ticksMark(beg), ScoreEntry.ticksMark(end)).size();
      jPopupMenu.add(getJLabel(String.format("note count: %d", count)));
      jPopupMenu.addSeparator();
      jPopupMenu.add(new JMenuItem("cancel", ComponentFactory.icon_cancel));
      Point point = abstractPlugin.getDialog().getMousePosition();
      // FIXME point may be null if mouse not over dialog
      jPopupMenu.show(abstractPlugin.getDialog(), point.x, point.y);
    } else
      scoreModel.displayConfiguration.flashString("menu empty");
  }
}
