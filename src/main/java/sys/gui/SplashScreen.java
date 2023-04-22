// code by jph
package sys.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;

import sys.OperatingSystem;

/** SplashScreen features transparency. SplashScreen is an alternative to {@link java.awt.SplashScreen} */
public class SplashScreen {
  private JFrame jFrame;
  private BufferedImage bufferedImage = null;
  private String string = "";
  private JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      if (Objects.nonNull(bufferedImage))
        graphics.drawImage(bufferedImage, 0, 0, jFrame);
      graphics.setColor(Color.white);
      graphics.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
      int pix = (width - graphics.getFontMetrics().stringWidth(string)) / 2;
      graphics.drawString(string, Math.max(3, pix), height - 14);
    }
  };
  final int width;
  final int height;

  private void setString(String string) {
    this.string = string;
    jComponent.repaint();
  }

  Handler handler = new Handler() {
    @Override
    public synchronized void publish(LogRecord logRecord) {
      string = logRecord.getMessage();
      jComponent.repaint();
    }

    @Override
    public void flush() {
      // n.a.
    }

    @Override
    public void close() throws SecurityException {
      // n.a.
    }
  };
  Timer myTimer = null;

  private SplashScreen(String string, File file) throws Exception {
    bufferedImage = ImageIO.read(file);
    jFrame = new JFrame(" "); // non-empty, otherwise icon does not appear centered
    jFrame.setIconImage(ComponentFactory.getIcon(string).getImage());
    jFrame.setUndecorated(true);
    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    width = bufferedImage.getWidth();
    height = bufferedImage.getHeight();
    jFrame.setBounds((screen.width - width) / 2, (screen.height - height) / 2, width, height);
    Container container = jFrame.getContentPane();
    container.setLayout(new BorderLayout());
    jComponent.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent myMouseEvent) {
        fastDispose();
      }
    });
    container.add("Center", jComponent);
    jFrame.setAlwaysOnTop(true);
    if (OperatingSystem.TYPE.equals(OperatingSystem.WINDOWS)) {
      myTimer = new Timer();
      myTimer.schedule(new TimerTask() {
        double tim = 0;

        @Override
        public void run() {
          try {
//            AWTUtilities.setWindowOpaque(jFrame, false);
//            AWTUtilities.setWindowOpacity(jFrame, (float) Math.sin(tim));
            tim += 0.02;
            if (Math.PI * 3 / 4 < tim)
              myTimer.cancel();
          } catch (Exception myException) {
            myException.printStackTrace();
            myTimer.cancel();
            System.out.println("terminate splashscreen timer after exception");
          }
        }
      }, 0, 20);
    }
    jFrame.setLocationRelativeTo(null);
    jFrame.setVisible(true);
    handler.setLevel(Level.ALL);
    Logger.getGlobal().addHandler(handler); // it's ok to register to logs here
  }

  private void fastDispose() {
    Logger.getGlobal().removeHandler(handler);
    if (myTimer != null)
      myTimer.cancel();
    jFrame.dispose();
    instance = null;
  }

  public static void hide() {
    if (instance != null)
      instance.fastDispose();
  }

  private static SplashScreen instance = null;

  public static void setText(String myString) {
    if (instance != null)
      instance.setString(myString);
  }

  public static void create(String myString, File myFile) {
    try {
      instance = new SplashScreen(myString, myFile);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  public static void main(String[] args) {
    SplashScreen.create("icon32/blank.png", new File("get/img/cover/splash_blue.jpg"));
  }
}
