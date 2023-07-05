// code by jph
package tpf.gui.dat;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;

import ch.alpine.bridge.lang.SI;
import eng.KeyMode;
import eng.scr.Score;
import sys.gui.StandardMenu;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Composer;
import tpf.dat.KeyModeDatabase;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.TempoDatabase;
import tpf.eng.mod.GitTagModels;
import tpf.eng.mod.TagModel;
import tpf.gui.ComponentFactory;

public class TagSelectorMenu extends StandardMenu {
  public static JButton createJButton(TagSelector tagSelector, Collection<Composer> composers, Collection<Musedata> list) {
    JButton jButton = ComponentFactory.getJButton("icon.cls.gif", "view directory");
    jButton.addActionListener(myActionEvent -> new TagSelectorMenu(tagSelector, composers, list).south(jButton));
    return jButton;
  }

  public static final String[] roman = new String[] { "0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII" };
  public static final ImageIcon placeholder = ComponentFactory.ICON_NULL;
  public static final int limit = 32; // height of one std menuItem is 21 pixels (min screen height 720)
  // ---
  final TagSelector tagSelector;
  final Collection<Composer> composers;

  TagSelectorMenu(TagSelector tagSelector, Collection<Composer> composers, Collection<Musedata> collection) {
    this.tagSelector = tagSelector;
    // new LazyMouse(myMouseEvent -> create()).addListenersTo(myJButton);
    this.composers = composers;
  }

  @Override
  public void design(JPopupMenu jPopupMenu) {
    for (Composer composer : composers) {
      int size = composer.getList().size();
      if (size <= limit) {
        JMenu jMenu = build(composer, composer.getList().stream(), "");
        jPopupMenu.add(jMenu);
      } else {
        int count = 0;
        for (int c1 = 0; c1 < size; c1 += limit) {
          ++count;
          JMenu jMenu = build(composer, composer.getList().stream().skip(c1).limit(limit), " (" + roman[count] + ")");
          jPopupMenu.add(jMenu);
        }
      }
    }
  }

  private JMenu build(Composer composer, Stream<Musedata> stream, String string) {
    JMenu jMenu = new JMenu(composer.getFullname() + string);
    stream.forEach(musedata -> addItems(jMenu, musedata));
    jMenu.setIcon(composer.getImageIcon());
    Dimension dimension = jMenu.getPreferredSize();
    dimension.height += 2;
    jMenu.setPreferredSize(dimension);
    return jMenu;
  }

  private void addItems(JMenu jMenu, Musedata musedata) {
    List<Tag> list = musedata.getTagStream().collect(Collectors.toList());
    int size = list.size();
    if (size <= limit)
      jMenu.add(build(musedata));
    else {
      JMenu jMenuInter = new JMenu(musedata.get2ndPart() + " (" + size + ")");
      jMenuInter.setToolTipText(musedata.getDescription(null));
      for (int count = 0; count < size; count += limit)
        jMenuInter.add(build(musedata, count, list.subList(count, Math.min(count + limit, size))));
      appendDirectory(jMenuInter, musedata);
      jMenuInter.setIcon(musedata.isKeyModeComplete() ? ComponentFactory.getIcon("icon.st2.png") : placeholder); // star
      jMenu.add(jMenuInter);
    }
  }

  private JMenuItem build(Musedata musedata) {
    int count = (int) musedata.getTagStream().count();
    JMenuItem jMenuItem;
    if (count == 0) {
      jMenuItem = new JMenuItem(musedata.get2ndPart());
      jMenuItem.setToolTipText(musedata.getDescription(null));
      jMenuItem.setEnabled(false);
    } else {
      JMenu jMenu = new JMenu(musedata.get2ndPart() + " (" + count + ")");
      jMenu.setIcon(musedata.isKeyModeComplete() ? ComponentFactory.getIcon("icon.st2.png") : ComponentFactory.ICON_NULL); //
      jMenu.setToolTipText(musedata.getDescription(null));
      musedata.getTagStream().forEach(tag -> jMenu.add(createJMenuItem(tag)));
      jMenu.addMenuListener(getListener(musedata.getTagStream().collect(Collectors.toList())));
      appendDirectory(jMenu, musedata);
      jMenuItem = jMenu;
    }
    return jMenuItem;
  }

  private Map<Tag, JMenuItem> items = new HashMap<>();

  private JMenuItem createJMenuItem(Tag tag) {
    JMenuItem myJMenuItem = createJMenuItem(tagSelector, tag);
    items.put(tag, myJMenuItem);
    return myJMenuItem;
  }

  private JMenu build(Musedata musedata, int offset, List<Tag> list) {
    JMenu jMenu = new JMenu(musedata.get2ndPart() + " [" + offset + "..." + (offset + list.size() - 1) + "]");
    list.forEach(tag -> jMenu.add(createJMenuItem(tag)));
    jMenu.addMenuListener(getListener(list));
    return jMenu;
  }

  public static JMenuItem createJMenuItem(TagSelector tagSelector, Tag tag) {
    String tempo = TempoDatabase.getInstance().containsKey(tag) ? "\u3000\u2669=" + TempoDatabase.getInstance().getTempo(tag, SI.PER_MINUTE.quantity(-1)) : "";
    Optional<KeyMode> optional = KeyModeDatabase.INSTANCE.getKeyMode(tag, false);
    String mode = optional.isPresent() ? "\u3000" + optional.orElseThrow() : "";
    final JMenuItem jMenuItem = new JMenuItem(tag.title + tempo + mode);
    jMenuItem.addMouseListener(new MouseAdapter() {
      volatile boolean myBoolean = false;

      @Override
      public void mouseEntered(MouseEvent myMouseEvent) {
        myBoolean = true;
        jMenuItem.setIcon(EncodingIcon.MAP.get(tag.getEncoding()));
        new Thread(() -> {
          try {
            Score score = TagIO.read(tag);
            if (myBoolean) {
              StringBuilder stringBuilder = new StringBuilder();
              stringBuilder.append(score.title);
              stringBuilder.append('\u3000');
              stringBuilder.append(score.comment);
              stringBuilder.append('\u3000');
              stringBuilder.append("v=" + score.voices());
              stringBuilder.append('\u3000');
              stringBuilder.append(score.getMeter().toString());
              stringBuilder.append('\u3000');
              stringBuilder.append("git=" + GitTagModels.gitDirectoryExists(tag));
              jMenuItem.setToolTipText(stringBuilder.toString());
            }
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        }).start();
      }

      @Override
      public void mouseExited(MouseEvent myMouseEvent) {
        myBoolean = false;
        jMenuItem.setIcon(placeholder);
        jMenuItem.setToolTipText(null);
      }
    });
    jMenuItem.setIcon(placeholder);
    jMenuItem.addActionListener(myActionEvent -> tagSelector.selectionPerformed(tag)); // scores might have been copied, or moved
    return jMenuItem;
  }

  private MenuListener getListener(List<Tag> list) {
    return new MenuListener() {
      @Override
      public void menuSelected(MenuEvent menuEvent) {
        for (Tag tag : list)
          if (TagModel.getManagerFile(tag).exists())
            items.get(tag).setBackground(new Color(225, 225, 255));
      }

      @Override
      public void menuDeselected(MenuEvent myMenuEvent) {
        // n.a.
      }

      @Override
      public void menuCanceled(MenuEvent myMenuEvent) {
        // n.a.
      }
    };
  }

  private static void appendDirectory(JMenu jMenu, Musedata musedata) {
    jMenu.addSeparator();
    JMenuItem jMenuItem = new JMenuItem("open folder", ComponentFactory.getIcon("icon.fld.gif"));
    jMenuItem.addActionListener(myActionEvent -> GlobalSwitch.open(musedata.directory));
    jMenu.add(jMenuItem);
  }
}
