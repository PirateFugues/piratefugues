// code by jph
package tpf.plg.cfg;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ch.alpine.bridge.awt.LazyMouse;
import sys.gui.SLBack;
import tpf.eng.mod.ScoreModel;
import tpf.gui.StringInputDialog;
import tpf.plg.PanelGrid;

abstract class AdvancedTextField {
  JTextField jTextField = new JTextField() {
    @Override
    protected void paintComponent(Graphics _graphics) {
      Graphics2D graphics = (Graphics2D) _graphics;
      Dimension dimension = getSize();
      graphics.setColor(SLBack.BACKGROUND_1);
      graphics.fillRect(0, 0, dimension.width, dimension.height);
      // ---
      super.paintComponent(graphics);
    }
  };

  AdvancedTextField(String string, String toolTip) {
    jTextField.setText(string);
    new LazyMouse(mouseEvent -> {
      if (mouseEvent.getButton() == MouseEvent.BUTTON3) {
        StringInputDialog stringInputDialog = new StringInputDialog("", false) {
          @Override
          public void textAction(String myString) {
            shutdown();
            jTextField.setText(myString);
            // for (FocusListener myFocusListener : myJTextField.getFocusListeners())
            // myFocusListener.focusLost(new FocusEvent(myJTextField, FocusEvent.FOCUS_LOST));
          }
        };
        stringInputDialog.setLabel(toolTip);
        stringInputDialog.setPoint(mouseEvent.getLocationOnScreen());
        stringInputDialog.setText(jTextField.getText());
        stringInputDialog.showBlocking();
      }
    }).addListenersTo(jTextField);
    jTextField.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent documentEvent) {
        consume(jTextField.getText());
      }

      @Override
      public void removeUpdate(DocumentEvent documentEvent) {
        consume(jTextField.getText());
      }

      @Override
      public void changedUpdate(DocumentEvent documentEvent) {
        consume(jTextField.getText());
      }
    });
    jTextField.setToolTipText(toolTip);
    jTextField.setFont(new Font(Font.DIALOG, Font.PLAIN, 13)); // original is 12
    jTextField.setOpaque(false);
  }

  abstract void consume(String myString);
}

class TitleGrid extends PanelGrid {
  TitleGrid(ScoreModel scoreModel) {
    super(2);
    // ---
    {
      JPanel jPanel = addPanel();
      jPanel.setLayout(new BorderLayout());
      AdvancedTextField advancedTextField = new AdvancedTextField(scoreModel.myScore.title, "score title") {
        @Override
        void consume(String string) {
          scoreModel.myScore.title = string;
        }
      };
      // myJTextField.addFocusListener(new FocusAdapter() {
      // @Override
      // public void focusLost(FocusEvent myFocusEvent) {
      // myScoreModel.myScore.title = myJTextField.getText();
      // }
      // });
      scoreModel.metaSubscribers.add(score -> advancedTextField.jTextField.setText(score.title));
      jPanel.add("Center", advancedTextField.jTextField);
    }
    {
      JPanel jPanel = addPanel();
      jPanel.setLayout(new BorderLayout());
      AdvancedTextField advancedTextField = new AdvancedTextField(scoreModel.myScore.comment, "score comment") {
        @Override
        void consume(String string) {
          scoreModel.myScore.comment = string;
        }
      };
      // JTextField myJTextField = createJTextField("score comment");
      // myJTextField.addFocusListener(new FocusAdapter() {
      // @Override
      // public void focusLost(FocusEvent myFocusEvent) {
      // myScoreModel.myScore.comment = myJTextField.getText();
      // }
      // });
      scoreModel.metaSubscribers.add(myScore -> advancedTextField.jTextField.setText(myScore.comment));
      jPanel.add("Center", advancedTextField.jTextField);
    }
  }
}
