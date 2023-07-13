// code by jph
package tpf.plg.cfg;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ch.alpine.bridge.awt.LazyMouse;
import tpf.eng.mod.ScoreModel;
import tpf.gui.StringInputDialog;
import tpf.plg.PanelGrid;

abstract class AdvancedTextField {
  JTextField jTextField = new JTextField();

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
    super(3);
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
      scoreModel.metaSubscribers.add(myScore -> advancedTextField.jTextField.setText(myScore.comment));
      jPanel.add("Center", advancedTextField.jTextField);
    }
    {
      JPanel jPanel = addPanel();
      jPanel.setLayout(new BorderLayout());
      AdvancedTextField advancedTextField = new AdvancedTextField(scoreModel.myScore.getStaffPartition().toString(), "staff partition") {
        @Override
        void consume(String string) {
          scoreModel.myScore.staffPartition = string;
        }
      };
      scoreModel.metaSubscribers.add(myScore -> advancedTextField.jTextField.setText(myScore.getStaffPartition().toString()));
      jPanel.add("Center", advancedTextField.jTextField);
    }
  }
}
