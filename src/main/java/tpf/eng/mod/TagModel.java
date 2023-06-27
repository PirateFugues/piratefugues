// code by jph
package tpf.eng.mod;

import java.io.File;
import java.io.IOException;
import java.util.Set;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import eng.enc.Encoding;
import eng.gui.ComponentFactory;
import eng.scr.Score;
import sys.Filename;
import sys.gui.ConfirmDialog;
import sys.io.DeleteDirectoryWrap;
import tmp.Manager;
import tpf.HcSvntDracones;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.sub.SaveSubscriber;
import tpf.eng.sub.SubscriberList;
import tpf.gui.dat.CreateDialog;
import tpf.prj.bas.Condition;
import tpf.utl.ext.Git;

/** score plus resource location for saving */
public abstract class TagModel extends ScoreModel {
  private static File getRoot() {
    return LocalStatic.getBranch("tagmodel");
  }

  public static File getTagDirectory(Tag tag) {
    return getTagDirectory(getRoot(), tag);
  }

  public static File getTagDirectory(File root, Tag tag) {
    File dir = new File(root, tag.musedata.toString());
    dir.mkdir();
    dir = new File(dir, tag.title);
    dir.mkdir();
    return dir;
  }

  public static boolean existsTagDirectory(Tag tag) {
    return new File(new File(getRoot(), tag.musedata.toString()), tag.title).exists();
  }

  public static File getManagerFile(Tag tag) {
    return new File(getTagDirectory(tag), tag.title + ".properties");
  }

  private static void deleteTagDirectory(Tag tag) throws IOException {
    DeleteDirectoryWrap.of(getTagDirectory(tag), 5, 1000);
  }

  /** @param myBoolean determines if files are to be deleted
   * @throws IOException */
  public static void deleteInvalidProperties(boolean myBoolean) throws IOException {
    for (File myMusedataFile : getRoot().listFiles())
      if (myMusedataFile.isDirectory()) {
        for (File myFile : myMusedataFile.listFiles()) {
          if (myFile.isDirectory()) {
            String myString = myMusedataFile.getName() + '.' + new Filename(myFile).title();
            Tag tag = Tag.fromString(myString);
            if (tag == null) {
              System.out.println("invalid " + myFile);
              if (myBoolean) {
                DeleteDirectoryWrap.of(myFile, 5, 1000);
              }
            }
          } else
            System.out.println("unexpected " + myFile);
        }
        if (myMusedataFile.listFiles().length == 0) {
          System.out.println("empty " + myMusedataFile);
          if (myBoolean) {
            myMusedataFile.delete();
            System.out.println("deleted " + myMusedataFile);
          }
        }
      }
  }

  public static TagModel create(Tag tag, Score myScore, Set<Condition> mySet) throws IOException {
    if (tag.getEncoding().equals(Encoding.NATIVE)) {
      if (GlobalSwitch.GLOBAL.disableGitUsage)
        GitTagModels.destroyGit(tag); // without deletion of history -> sync trouble later
      if (Git.version() != null && !GlobalSwitch.GLOBAL.disableGitUsage)
        return new GitTagModel(tag, myScore, mySet);
      return new SaveableTagModel(tag, myScore, mySet);
    }
    return new CloneableTagModel(tag, myScore, mySet);
  }

  // ---
  public final Tag sourceTag;
  public final SubscriberList<SaveSubscriber> saveSubscribers = new SubscriberList<>();

  protected TagModel(Tag tag, Score myScore, Set<Condition> mySet) {
    super(new Manager(getManagerFile(tag)), myScore, mySet);
    sourceTag = tag;
  }

  public final Tag cloneAction() {
    CreateDialog myCreateDialog = new CreateDialog("Save as ...");
    myCreateDialog.setTitle(sourceTag.title + "_clone", true);
    myCreateDialog.setVoices(myScore.voices(), false);
    myCreateDialog.setOpenOption(false);
    if (myCreateDialog.showBlocking()) {
      Tag tag = myCreateDialog.touchScore(myScore);
      System.out.println(tag);
      try {
        HcSvntDracones.standardFrames(HcSvntDracones.fromTag(tag));
      } catch (IOException e) {
        e.printStackTrace();
      }
      return tag;
    }
    return null;
  }

  public void deleteManagerFile() {
    File myFile = getManagerFile(sourceTag);
    if (myFile.exists()) {
      myFile.delete();
      System.out.println("deleted " + myFile);
    } else
      System.out.println("file not found: " + myFile);
  }

  public void deleteTagDirectory() throws IOException {
    deleteTagDirectory(sourceTag);
  }

  @Override
  public String getTitle() {
    return sourceTag.toString();
  }

  public void addMenuItems(JPopupMenu myJPopupMenu) {
    {
      JMenuItem myJMenuItem = new JMenuItem("save score [ctrl+s]", ComponentFactory.getIcon("icon.fsv.png"));
      myJMenuItem.addActionListener(myActionEvent -> saveBlocking());
      myJPopupMenu.add(myJMenuItem);
    }
    {
      JMenuItem myJMenuItem = new JMenuItem("clone into new score", ComponentFactory.getIcon("icon.lid.gif"));
      myJMenuItem.setToolTipText("manifest score at new location");
      myJMenuItem.addActionListener(myActionEvent -> cloneAction());
      myJPopupMenu.add(myJMenuItem);
    }
    {
      JMenu myJMenu = new JMenu("re-load and ...");
      myJMenu.setToolTipText("discard any modification in score, load last saved");
      myJMenu.setIcon(ComponentFactory.getIcon("icon.ara.png"));
      {
        JMenuItem myJMenuItem = new JMenuItem("keep settings", ComponentFactory.getIcon("icon.tup.gif"));
        myJMenuItem.addActionListener(myActionEvent -> {
          close();
          reinvoke();
        });
        myJMenu.add(myJMenuItem);
      }
      {
        JMenuItem myJMenuItem = new JMenuItem("reset settings to default", ComponentFactory.getIcon("icon.ara.png"));
        myJMenuItem.addActionListener(myActionEvent -> {
          close();
          deleteManagerFile();
          reinvoke();
        });
        myJMenu.add(myJMenuItem);
      }
      myJPopupMenu.add(myJMenu);
    }
    {
      JMenuItem myJMenuItem = new JMenuItem("navigate to source file", ComponentFactory.getIcon("icon.fld.gif"));
      myJMenuItem.setToolTipText("navigate to " + sourceTag.file);
      myJMenuItem.addActionListener(myActionEvent -> GlobalSwitch.navigateTo(sourceTag.file));
      myJPopupMenu.add(myJMenuItem);
    }
    {
      JMenuItem myJMenuItem = new JMenuItem("delete score [?]", ComponentFactory.ICON_TRASH);
      myJMenuItem.setToolTipText("delete score, configuration, and history for " + sourceTag.file);
      myJMenuItem.addActionListener(myActionEvent -> {
        if (ConfirmDialog.typeYes("delete source file & close\n\u3000" + sourceTag)) {
          close();
          try {
            deleteTagDirectory();
          } catch (IOException e) {
            e.printStackTrace();
          }
          sourceTag.file.delete();
        }
      });
      myJPopupMenu.add(myJMenuItem);
    }
  }

  protected void reinvoke() {
    try {
      HcSvntDracones.standardFrames(TagModel.create(sourceTag, ScoreIO.read(sourceTag), conditionMap.keySet()));
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
