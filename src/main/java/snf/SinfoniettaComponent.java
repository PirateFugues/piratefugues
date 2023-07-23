package snf;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ch.alpine.bridge.awt.RenderQuality;

class SinfoniettaComponent extends JPanel {
  private static final int GRID = 48;
  private static final int ROWS = 13;
  private static final int COLS = 19;
  private static final int TOTAL = ROWS * COLS;
  private static final int MENU = COLS - 1;
  private static final int EXIT = TOTAL - 1;
  private static final int CONF = 0; // * COLS;
  private static final int PREV = (ROWS - 1) / 2 * COLS;
  private static final int NEXT = PREV + COLS - 1;
  private static final int PLAY = TOTAL - COLS + (COLS - 1) / 2;
  private static final Font FONT = new Font(Font.DIALOG, Font.PLAIN, 40);
  // ---
  public final JButton jButtonMenu = new JButton("\u21c5");
  public final JButton jButtonConf = new JButton("\u2261");
  public final JButton jButtonPlay = new JButton("\u23f5");
  private final JButton jButtonPrev = new JButton("\u2397");
  private final JButton jButtonNext = new JButton("\u2398");
  public final JButton jButtonExit = new JButton("\u2716");
  private PagesContainer pagesContainer = null;
  private int count_repaint = 0;

  public List<JComponent> allButtons() {
    return List.of( //
        jButtonMenu, //
        jButtonConf, //
        jButtonExit, //
        jButtonPlay, //
        jButtonPrev, //
        jButtonNext);
  }

  public SinfoniettaComponent() {
    setLayout(new GridLayout(ROWS, COLS));
    allButtons().forEach(c -> c.setForeground(SinfoniettaPtr.GLOBAL.colorForeground));
    allButtons().forEach(c -> c.setBackground(SinfoniettaPtr.GLOBAL.colorBackground));
    allButtons().forEach(c -> c.setFont(FONT));
    {
      // jButtonPlay.addActionListener(e -> {
      // jButtonMenu.setVisible(!jButtonMenu.isVisible());
      // });
      jButtonPrev.addActionListener(e -> {
        if (pagesContainer.decr())
          repaint();
      });
      jButtonNext.addActionListener(e -> {
        if (pagesContainer.incr())
          repaint();
      });
    }
    for (int count = 0; count < TOTAL; ++count) {
      JComponent jComponent = switch (count) {
      case MENU -> jButtonMenu;
      case EXIT -> jButtonExit;
      case CONF -> jButtonConf;
      case PREV -> jButtonPrev;
      case NEXT -> jButtonNext;
      case PLAY -> jButtonPlay;
      default -> new JLabel();
      };
      jComponent.setVisible(false);
      add(jComponent);
    }
    allButtons().forEach(c -> c.setVisible(true));
  }

  @Override
  protected void paintComponent(Graphics _g) {
    if (Objects.nonNull(pagesContainer)) {
      BufferedImage bufferedImage = pagesContainer.getImage();
      _g.drawImage(bufferedImage, 0, 0, null);
      _g.setColor(Color.WHITE);
      Dimension dimension = getSize();
      int w = bufferedImage.getWidth();
      int h = bufferedImage.getHeight();
      if (0 < dimension.width - w)
        _g.fillRect(w, 0, dimension.width - w, h);
      if (0 < dimension.height - h)
        _g.fillRect(0, h, dimension.width, dimension.height - h);
    }
    ++count_repaint;
    Graphics2D graphics = (Graphics2D) _g;
    RenderQuality.setQuality(graphics);
    graphics.setColor(Color.GRAY);
    graphics.drawString("" + count_repaint, 0, 12);
  }

  public void drawLabel(Graphics _g) {
    Graphics2D graphics = (Graphics2D) _g;
    graphics.setColor(Color.WHITE);
    graphics.fillRect(0, 0, 1000, 1000);
    graphics.setColor(Color.BLACK);
    // graphics.setFont(new Font(Font.DIALOG,));
    // graphics.drawString(">", count_repaint, count_repaint);
    int char_offset = 0x2100;
    RenderQuality.setQuality(graphics);
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, GRID / 2));
    for (int x = 0; x < 16; ++x)
      graphics.drawString(String.format("%x", x), GRID + x * GRID, GRID);
    for (int y = 0; y < 16; ++y)
      graphics.drawString(String.format("%x", y), 0, 2 * GRID + y * GRID);
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, GRID));
    for (int y = 0; y < 16; ++y)
      for (int x = 0; x < 16; ++x) {
        String string = new String(new int[] { char_offset + y * 16 + x }, 0, 1);
        graphics.drawString(string, GRID + x * GRID, 2 * GRID + y * GRID);
      }
  }

  public void set(PagesContainer pagesContainer) {
    this.pagesContainer = pagesContainer;
    repaint();
  }
}
