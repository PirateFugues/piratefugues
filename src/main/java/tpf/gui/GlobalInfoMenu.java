// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.sonata.enc.ly.LilypondPdfFormat;
import ch.alpine.sonata.enc.ly.LilypondPngFormat;
import sys.DesktopHelper;
import sys.dat.Manager;
import sys.dat.ManagerOp;
import sys.gui.StandardMenu;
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
  final Manager user = LocalStatic.INSTANCE.getUserManager(getClass());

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
      jMenuItem.addActionListener(_ -> //
      DialogFieldsEditor.show(jPopupMenu, GlobalPtr.GLOBAL, null, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("global switches", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(_ -> //
      DialogFieldsEditor.show(jPopupMenu, GlobalSwitch.GLOBAL, null, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("colors", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(_ -> //
      DialogFieldsEditor.show(jPopupMenu, ColorUtil.GLOBAL, null, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("layout params", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(_ -> //
      DialogFieldsEditor.show(jPopupMenu, FieldsEditorParam.GLOBAL, null, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("lilypond pdf", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(_ -> //
      DialogFieldsEditor.show(jPopupMenu, LilypondPdfFormat.LAYOUT, null, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("lilypond png", ComponentFactory.getIcon("icon.cogs.png"));
      jMenuItem.addActionListener(_ -> //
      DialogFieldsEditor.show(jPopupMenu, LilypondPngFormat.LAYOUT, null, LocalStatic.resourceLocator()::trySave));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("browse " + ThePirateFugues.class.getSimpleName() + " website", //
          ComponentFactory.getIcon("icon.wc3.png"));
      jMenuItem.addActionListener(_ -> {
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
      jTextField.addActionListener(_ -> {
        String text = jTextField.getText().trim();
        user.setProperty("Keywords", text);
        user.manifest();
        final String search = text.replace(' ', '+');
        File file = new File(new File("get", "properties"), GlobalInfoMenu.class.getName() + ".properties");
        try {
          for (String string : ManagerOp.lines(file.toPath()))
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
      jMenuItem.addActionListener(_ -> {
        File myFile = new File("get/properties", GlobalInfoMenu.class.getName() + ".properties");
        DesktopHelper.open(myFile.toPath());
      });
      // myJPopupMenu.add(myJMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem( //
          LilypondFontBrowser.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.flt.png"));
      jMenuItem.addActionListener(_ -> {
        new Thread(() -> {
          try {
            new LilypondFontBrowser(NotationFonts.valuesLilypondFont());
          } catch (IOException e) {
            throw new UncheckedIOException(e);
          }
        }).start();
        JOptionPane.showMessageDialog(null, "Browser will open, once complete.", "Please be patient...", JOptionPane.INFORMATION_MESSAGE);
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem(CanonListing.class.getSimpleName(), ComponentFactory.ICON_NULL);
      jMenuItem.addActionListener(_ -> {
        try {
          CanonListing myCanonListing = new CanonListing(Canon.allValues());
          DesktopHelper.open(myCanonListing.file.toPath());
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      });
      jPopupMenu.add(jMenuItem);
    }
    // ---
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("about " + ThePirateFugues.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.info.png"));
      jMenuItem.addActionListener(_ -> new AboutDialog().setVisible(true));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    jPopupMenu.add(new JMenuItem("close menu", ComponentFactory.getIcon("icon.nop.gif")));
  }
}
