// code by jph
package tpf.gui;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Timer;
import java.util.TimerTask;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;

import sys.OperatingSystem;
import sys.gui.ComponentFactory;

/** SplashScreen features transparency. SplashScreen is an alternative to {@link java.awt.SplashScreen} */
public class SplashImage {
  private JFrame jFrame;
  private BufferedImage bufferedImage = null;
  private JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      if (bufferedImage != null)
        graphics.drawImage(bufferedImage, 0, 0, screen.width, screen.height, jFrame);
    }
  };
  final Dimension screen;
  Timer timer = null;

  private SplashImage(String string, File file) throws Exception {
    bufferedImage = ImageIO.read(file);
    jFrame = new JFrame(string);
    jFrame.setIconImage(ComponentFactory.getIcon("icon32/blank.png").getImage());
    jFrame.setUndecorated(true);
    // ---
    screen = Toolkit.getDefaultToolkit().getScreenSize();
    // System.out.println("screen size " + myScreen);
    jFrame.setBounds(0, 0, screen.width, screen.height);
    Container container = jFrame.getContentPane();
    container.setLayout(new BorderLayout());
    jComponent.addMouseListener(new MouseAdapter() {
      boolean fused = true;

      @Override
      public void mousePressed(MouseEvent mouseEvent) {
        if (fused)
          slowDispose();
        fused = false;
      }
    });
    container.add("Center", jComponent);
    jFrame.setAlwaysOnTop(true);
    if (OperatingSystem.isWindows()) {
      timer = new Timer();
      timer.schedule(new TimerTask() {
        double tim = 0;

        @Override
        public void run() {
          try {
            // AWTUtilities.setWindowOpaque(jFrame, false);
            // AWTUtilities.setWindowOpacity(jFrame, (float) Math.sin(tim));
            tim += 0.02;
            if (Math.PI / 2 < tim)
              timer.cancel();
          } catch (Exception exception) {
            exception.printStackTrace();
            timer.cancel();
            System.out.println("terminate splashscreen timer after exception");
          }
        }
      }, 0, 20);
    }
    jFrame.setVisible(true);
  }

  private void slowDispose() {
    if (timer != null)
      timer.cancel();
    timer = new Timer();
    timer.schedule(new TimerTask() {
      double tim = Math.PI / 2;

      @Override
      public void run() {
        try {
          // AWTUtilities.setWindowOpaque(jFrame, false);
          // AWTUtilities.setWindowOpacity(jFrame, (float) Math.min(Math.sin(tim), 1)); // (float) tim);
          tim -= 0.02;
          if (tim < 0) {
            timer.cancel();
            jFrame.dispose();
          }
        } catch (Exception myException) {
          myException.printStackTrace();
          timer.cancel();
          jFrame.dispose();
          System.out.println("terminate splashscreen timer after exception");
        }
      }
    }, 0, 20);
  }

  public static void create(String string, File file) {
    try {
      new SplashImage(string, file);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }
}
