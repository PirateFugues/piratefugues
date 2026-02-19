// code by jph
package tpf.gui;

import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import ch.alpine.tensor.ext.PathName;
import ch.alpine.tensor.ext.ResourceData;
import sys.dat.Manager;
import sys.gui.ImageExport;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.plg.AbstractPlugin;
import tpf.plg.Plugin;

// TODO TPF name is too generic
public class Textures {
  private static Textures instance = null;

  public static final Textures getInstance() {
    if (instance == null)
      instance = new Textures();
    return instance;
  }

  // ---
  final Manager manager = LocalStatic.getUserManager(getClass());
  final File root = LocalStatic.getBranch("texture");
  final File root_icons = LocalStatic.getBranch("texture_icons");

  /** generates icons for texture images for preview in menu */
  void generateTextureIcons() {
    for (File file : root.listFiles())
      if (!file.isDirectory())
        try {
          System.out.println(file);
          BufferedImage bufferedImage = ImageIO.read(file);
          bufferedImage = bufferedImage.getSubimage(0, 0, //
              Math.min(32, bufferedImage.getWidth()), //
              Math.min(20, bufferedImage.getHeight()));
          ImageExport.of(new File(root_icons, PathName.of(file.toPath()).title() + ".png").toPath(), bufferedImage);
        } catch (Exception exception) {
          System.out.println("problem with " + file);
          exception.printStackTrace();
        }
  }

  public void install(JPopupMenu jPopupMenu, AbstractPlugin myAbstractPlugin) {
    List<File> list = Stream.of(root.listFiles()) //
        .filter(file -> !file.isDirectory()) //
        .sorted() //
        .collect(Collectors.toList());
    // ---
    int count = 0;
    final int limit = 28;
    for (int offset = 0; offset < list.size(); offset += limit) {
      ++count;
      JMenu jMenu = new JMenu("background (" + count + ")");
      jMenu.setIcon(ComponentFactory.getIcon("icon.pvz.gif"));
      list.stream().skip(offset).limit(limit).forEach(myFile -> {
        PathName filename = PathName.of(myFile.toPath());
        JMenuItem jMenuItem = new JMenuItem(myFile.getName());
        File iconFile = new File(root_icons, filename.title() + ".png");
        if (iconFile.exists())
          jMenuItem.setIcon(new ImageIcon(iconFile.toString()));
        jMenuItem.setPreferredSize(new Dimension(jMenuItem.getPreferredSize().width, 20));
        jMenuItem.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent myMouseEvent) {
            action(myAbstractPlugin, myFile);
          }
        });
        jMenuItem.addActionListener(myActionEvent -> action(myAbstractPlugin, myFile));
        jMenu.add(jMenuItem);
      });
      jMenu.addSeparator();
      {
        JMenuItem jMenuItem = new JMenuItem("update icons", ComponentFactory.getIcon("icon.ara.png"));
        jMenuItem.addActionListener(myActionEvent -> generateTextureIcons());
        jMenuItem.setToolTipText("new icons will appear after a restart");
        jMenu.add(jMenuItem);
      }
      {
        JMenuItem jMenuItem = new JMenuItem("open folder", ComponentFactory.getIcon("icon.fld.gif"));
        jMenuItem.addActionListener(myActionEvent -> GlobalSwitch.open(root));
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
  }

  private void action(AbstractPlugin abstractPlugin, File file) {
    manager.setProperty("" + abstractPlugin.getPlugin(), file.getName());
    manager.manifest();
    paint(abstractPlugin);
  }

  public BufferedImage getBufferedImage(Plugin plugin) {
    String key = "" + plugin;
    File file = null;
    if (manager.containsKey(key)) {
      file = new File(root, manager.getString("" + plugin, "irrelevant"));
      if (file.exists())
        try {
          return ImageIO.read(file);
        } catch (Exception exception) {
          System.out.println("failed with " + file);
        }
    }
    try {
      return ResourceData.bufferedImage("/tpf/img/cover/decorative.jpg");
    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }

  public void paint(AbstractPlugin abstractPlugin) {
    abstractPlugin.setBufferedImage(getBufferedImage(abstractPlugin.getPlugin()));
  }
}
