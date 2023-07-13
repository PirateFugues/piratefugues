// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.tensor.ext.FileNameJoin;
import eng.enc.ly.LilypondPdfFormat;
import eng.enc.ly.LilypondPngFormat;
import sys.DesktopHelper;
import sys.gui.StandardMenu;
import tmp.Manager;
import tmp.ManagerOp;
import tpf.ThePirateFugues;
import tpf.cfg.GlobalPtr;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.can.Canon;
import tpf.dat.can.CanonListing;
import tpf.gui.ttf.NotationFonts;
import tpf.gui.win.AboutDialog;
import usr.dat.ttf.LilypondFontBrowser;

public class GlobalInfoMenu extends StandardMenu {
  // final Manager manager = new Manager(getClass());
  // ObjProp: 1 string
  final Manager user = LocalStatic.getUserManager(getClass());

  public static JButton createJButton() {
    JButton jButton = ComponentFactory.createJButton("icon.sh1.png", "support menu");
    // jButton.setBackground(Color.gray); // only relevant when opaque (?)
    jButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent myActionEvent) {
        new GlobalInfoMenu().south(jButton);
      }
    });
    //
    return jButton;
  }

  @Override
  protected void design(JPopupMenu jPopupMenu) {
    {
      JMenuItem jMenuItem = new JMenuItem("resource locator", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, GlobalPtr.GLOBAL, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("global switches", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, GlobalSwitch.GLOBAL, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("colors", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, Colors.GLOBAL, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("layout params", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, FieldsEditorParam.GLOBAL, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("lilypond pdf", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, LilypondPdfFormat.LAYOUT, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("lilypond png", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(actionEvent -> //
      DialogFieldsEditor.show(jPopupMenu, LilypondPngFormat.LAYOUT, null, false, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("browse " + ThePirateFugues.class.getSimpleName() + " website", //
          ComponentFactory.getIcon("icon.wc3.png"));
      jMenuItem.addActionListener(actionEvent -> {
        try {
          DesktopHelper.browse("http://djtascha.de/the-pirate-fugues/");
        } catch (Exception exception) {
          // ---
        }
      });
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      jPopupMenu.add(new JLabel("Search online resources", ComponentFactory.getIcon("icon.lgn.gif"), SwingConstants.LEFT));
      JTextField jTextField = new JTextField();
      jTextField.setText(user.getString("Keywords", ""));
      jTextField.setPreferredSize(new Dimension(100, 30));
      jTextField.setToolTipText("type keywords and press <enter> to launch search");
      jTextField.addActionListener(actionEvent -> {
        String text = jTextField.getText().trim();
        user.setProperty("Keywords", text);
        user.manifest();
        final String search = text.replace(' ', '+');
        File file = FileNameJoin.of("get", "properties", GlobalInfoMenu.class.getName() + ".properties");
        try {
          for (String string : ManagerOp.lines(file))
            DesktopHelper.browse(string.replace("@STRING", search));
        } catch (Exception exception) {
          // ---
        }
        jPopupMenu.setVisible(false);
      });
      jPopupMenu.add(jTextField);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("config");
      jMenuItem.addActionListener(actionEvent -> {
        File myFile = new File("get/properties", GlobalInfoMenu.class.getName() + ".properties");
        DesktopHelper.open(myFile);
      });
      // myJPopupMenu.add(myJMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem( //
          LilypondFontBrowser.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.flt.png"));
      jMenuItem.addActionListener(myActionEvent -> {
        new Thread(() -> new LilypondFontBrowser(NotationFonts.valuesLilypondFont())).start();
        JOptionPane.showMessageDialog(null, "Browser will open, once complete.", "Please be patient...", JOptionPane.INFORMATION_MESSAGE);
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem(CanonListing.class.getSimpleName(), ComponentFactory.ICON_NULL);
      jMenuItem.addActionListener(myActionEvent -> {
        CanonListing myCanonListing = new CanonListing(Canon.allValues());
        DesktopHelper.open(myCanonListing.file);
      });
      jPopupMenu.add(jMenuItem);
    }
    // ---
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("about " + ThePirateFugues.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.info.png"));
      jMenuItem.addActionListener(actionEvent -> new AboutDialog().setVisible(true));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    jPopupMenu.add(new JMenuItem("close menu", ComponentFactory.getIcon("icon.nop.gif")));
  }
}
