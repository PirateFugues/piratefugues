// code by jph
package tpf.mid.gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.math.SI;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.TpfStatics;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import tpf.cfg.TpfLocal;
import tpf.dat.Tag;
import tpf.dat.TempoDatabase;
import tpf.gui.ComponentFactory;

public abstract class ControlBPM {
  private static final int MIN = 20;
  private static final int MAX = 240;
  public final JPanel jPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
  private final JSlider jSlider = new JSlider(SwingConstants.HORIZONTAL, MIN, MAX, 100);
  /** only visible when slider is dragged */
  private final JLabel jLabel = new JLabel("", ComponentFactory.getIcon("icon.wth.png"), SwingConstants.LEFT); // icon.met.png
  boolean alwaysVisible = false;

  public ControlBPM() {
    jPanel.setOpaque(false);
    Hashtable<Integer, JComponent> hashtable = new Hashtable<>();
    List<Integer> list = new LinkedList<>();
    list.add(20);
    list.add(60);
    for (int myInt = 40; myInt <= MAX; myInt += 40)
      list.add(myInt);
    for (int myInt : list) {
      JLabel jLabel = new JLabel("" + myInt);
      jLabel.setFont(new Font("Courier", Font.PLAIN, 10));
      hashtable.put(myInt, jLabel);
    }
    jSlider.setLabelTable(hashtable);
    jSlider.setPreferredSize(new Dimension(280, 27));
    jSlider.setPaintLabels(true);
    jSlider.setToolTipText("quarters per minute");
    jSlider.setOpaque(false);
    jSlider.addFocusListener(new FocusListener() {
      @Override
      public void focusLost(FocusEvent myFocusEvent) {
        jLabel.setVisible(alwaysVisible || false);
      }

      @Override
      public void focusGained(FocusEvent myFocusEvent) {
        jLabel.setVisible(alwaysVisible || true);
      }
    });
    new LazyMouse(new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON2:
          String string = JOptionPane.showInputDialog("Enter exact tempo, e.g. 67.8[min^-1]");
          if (string != null)
            try {
              setBPM(Scalars.fromString(string));
            } catch (Exception exception) {
              exception.printStackTrace();
            }
          break;
        }
      }
    }).addListenersTo(jSlider);
    jSlider.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent myMouseEvent) {
        updateString();
      }
    });
    jSlider.addMouseMotionListener(new MouseMotionAdapter() {
      @Override
      public void mouseDragged(MouseEvent myMouseEvent) {
        userAction();
      }
    });
    jSlider.addMouseWheelListener(new MouseWheelListener() {
      @Override
      public void mouseWheelMoved(MouseWheelEvent myMouseWheelEvent) {
        setBPM(getBPM().add(SI.PER_MINUTE.equipWithUnit(-myMouseWheelEvent.getWheelRotation())));
        userAction();
      }
    });
    Score myScore = getScore();
    if (myScore != null) {
      setBPM(myScore.bpm);
      // updateString();
    }
    jPanel.add(jSlider);
    jLabel.setFont(new Font(Font.DIALOG, Font.PLAIN, 11));
    jLabel.setPreferredSize(new Dimension(200, 27));
    jLabel.setVisible(alwaysVisible || false);
    jPanel.add(jLabel);
  }

  private void updateString() {
    final Scalar bpm = getBPM();
    String string = "\u2669=" + bpm;
    Score score = getScore();
    if (score != null)
      string += " " + TpfStatics.friendlyTime(score.seconds());
    jLabel.setText(string);
  }

  private void userAction() {
    Scalar bpm = getBPM();
    Score score = getScore();
    if (score != null) {
      score.bpm = bpm;
      TempoDatabase.getInstance().setTempo(getTag(), bpm);
    }
    TpfLocal.INSTANCE.getMidiPut().setTempoInBPM(bpm); // a bit slow when audio is not yet active
    updateString();
  }

  public void setBPM(Scalar bpm) {
    jSlider.setValue(SI.PER_MINUTE.intValue(bpm));
    updateString();
  }

  public Scalar getBPM() {
    return SI.PER_MINUTE.equipWithUnit(jSlider.getValue());
  }

  /** @return Score to update bpm and display duration */
  public abstract Score getScore();

  public abstract Tag getTag();

  public void setPanelAlwaysVisible(boolean myBoolean) {
    alwaysVisible = myBoolean;
    jLabel.setVisible(alwaysVisible || false);
  }
}
