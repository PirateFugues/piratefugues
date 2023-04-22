// code by jph
package tpf.eng.mod;

import java.io.File;
import java.io.IOException;
import java.util.Set;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.Filename;
import sys.Manager;
import sys.gui.ComponentFactory;
import sys.gui.ConfirmDialog;
import sys.io.DeleteDirectoryWrap;
import tpf.HcSvntDracones;
import tpf.Local;
import tpf.LocalItem;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;
import tpf.eng.sub.SaveSubscriber;
import tpf.eng.sub.SubscriberList;
import tpf.gui.GlobalSwitch;
import tpf.gui.dat.CreateDialog;
import tpf.prj.bas.Condition;
import tpf.utl.ExploreExternal;
import tpf.utl.ext.Git;

/** score plus resource location for saving */
public abstract class TagModel extends ScoreModel {
  private static File getRoot() {
    return Local.getInstance().getBranch(LocalItem.Transient, "tagmodel");
  }

  public static File getTagDirectory(Tag myTag) {
    File myFile = new File(getRoot(), myTag.musedata.toString());
    myFile.mkdir();
    myFile = new File(myFile, myTag.title);
    myFile.mkdir();
    return myFile;
  }

  public static boolean existsTagDirectory(Tag myTag) {
    return new File(new File(getRoot(), myTag.musedata.toString()), myTag.title).exists();
  }

  public static File getManagerFile(Tag myTag) {
    return new File(getTagDirectory(myTag), myTag.title + ".properties");
  }

  private static void deleteTagDirectory(Tag myTag) throws IOException {
    DeleteDirectoryWrap.of(getTagDirectory(myTag), 5, 1000);
  }

  /** @param myBoolean determines if files are to be deleted
   * @throws IOException */
  public static void deleteInvalidProperties(boolean myBoolean) throws IOException {
    for (File myMusedataFile : getRoot().listFiles())
      if (myMusedataFile.isDirectory()) {
        for (File myFile : myMusedataFile.listFiles()) {
          if (myFile.isDirectory()) {
            String myString = myMusedataFile.getName() + '.' + new Filename(myFile).title();
            Tag myTag = Tag.fromString(myString);
            if (myTag == null) {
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

  public static TagModel create(Tag myTag, Score myScore, Set<Condition> mySet) throws IOException {
    if (myTag.getEncoding().equals(Encoding.NATIVE)) {
      if (GlobalSwitch.disableGitUsage.isSelected())
        GitTagModels.destroyGit(myTag); // without deletion of history -> sync trouble later
      if (Git.version() != null && !GlobalSwitch.disableGitUsage.isSelected())
        return new GitTagModel(myTag, myScore, mySet);
      return new SaveableTagModel(myTag, myScore, mySet);
    }
    return new CloneableTagModel(myTag, myScore, mySet);
  }

  // ---
  public final Tag sourceTag;
  public final SubscriberList<SaveSubscriber> saveSubscribers = new SubscriberList<>();

  protected TagModel(Tag myTag, Score myScore, Set<Condition> mySet) {
    super(new Manager(getManagerFile(myTag)), myScore, mySet);
    sourceTag = myTag;
  }

  public final Tag cloneAction() {
    CreateDialog myCreateDialog = new CreateDialog("Save as ...");
    myCreateDialog.setTitle(sourceTag.title + "_clone", true);
    myCreateDialog.setVoices(myScore.voices(), false);
    myCreateDialog.setOpenOption(false);
    if (myCreateDialog.showBlocking()) {
      Tag myTag = myCreateDialog.touchScore(myScore);
      System.out.println(myTag);
      try {
        HcSvntDracones.standardFrames(HcSvntDracones.fromTag(myTag));
      } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      return myTag;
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
      myJMenuItem.addActionListener(myActionEvent -> ExploreExternal.navigateTo(sourceTag.file));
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
            // TODO Auto-generated catch block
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
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
}
