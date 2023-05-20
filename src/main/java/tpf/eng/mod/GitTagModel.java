// code by jph
package tpf.eng.mod;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Set;
import java.util.Stack;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.Manager;
import sys.gui.ComponentFactory;
import sys.gui.ConfirmDialog;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;
import tpf.eng.sub.SaveSubscriber;
import tpf.eng.sub.StackSubscriber;
import tpf.eng.sub.TowerSubscriber;
import tpf.prj.bas.Condition;
import tpf.syn.Tower;
import tpf.syn.bld.TowerEvent;
import tpf.utl.ext.Git;

public final class GitTagModel extends SaveableTagModel {
  public Git git;
  /** controlled by toggle button in GUI */
  public boolean saveTowerActions = false;

  public GitTagModel(Tag tag, Score score, Set<Condition> set) {
    super(tag, score, set);
    // ---
    {
      Manager manager = new Manager(getManagerFile(tag));
      saveTowerActions = manager.getBoolean("saveTowerActions", saveTowerActions);
    }
    towerBuilder.stackSubscribers.add(new StackSubscriber() {
      @Override
      public void beforeEmit() {
        autoSave();
      }

      @Override
      public void towerProgress(TowerEvent towerEvent) {
        // n.a.
      }

      @Override
      public void stackChanged(Stack<Tower> stack) {
        // n.a.
      }
    });
    towerModel.towerSubscribers.add(new TowerSubscriber() {
      @Override
      public void installedTower(Tower tower) {
        // n.a.
      }

      @Override
      public void deinstalledTower() {
        autoSave(); // notify subscribers, add a table entry
      }
    });
    // ---
    File file = GitTagModels.getGitDirectory(tag);
    file.mkdir();
    try {
      git = new Git(file);
      saveSubscribers.add(new SaveSubscriber() {
        @Override
        public void save(Tag tag) {
          gitManifest();
        }
      });
      String revParse = git.revParse();
      if (revParse.equals("HEAD")) // case of new, empty git repo
        gitManifest();
      else
        checkout(revParse);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  protected void checkSync() {
    try {
      byte[] byteA = Files.readAllBytes(getGitScoreFile().toPath());
      byte[] byteB = Files.readAllBytes(sourceTag.file.toPath());
      System.out.println("SYNC? FILES EQUAL " + Arrays.equals(byteA, byteB));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  private File getGitScoreFile() {
    return new File(GitTagModels.getGitDirectory(sourceTag), sourceTag.title + "." + Encoding.NATIVE.appendix);
  }

  public void gitManifest() {
    try {
      ScoreIO.write(getGitScoreFile(), myScore);
      git.manifest();
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  public synchronized void checkout(String string) throws Exception {
    git.checkout(string);
    Score myGit = ScoreIO.read(getGitScoreFile());
    if (myGit.voices() == myScore.voices())
      myScore.plagiarizeFrom(myGit);
    metaSubscribers.forEach(myMetaSubscriber -> myMetaSubscriber.changed(myScore));
    fireChange(0, ticksWithBlank());
  }

  public void destroyGit() throws IOException {
    GitTagModels.destroyGit(sourceTag);
  }

  @Override
  protected final void protected_manifest() {
    super.protected_manifest();
    // ---
    // final String myKey = getClass().getSimpleName() + ".";
    // myKey +
    manager.setProperty("saveTowerActions", "" + saveTowerActions);
  }

  private void autoSave() {
    if (saveTowerActions) {
      System.out.println("autoSave");
      saveBlocking();
    }
  }

  @Override
  public void addMenuItems(JPopupMenu jPopupMenu) {
    super.addMenuItems(jPopupMenu);
    // ---
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("delete version history [?]", ComponentFactory.getIcon("plugin/icon.version.png"));
      jMenuItem.addActionListener(actionEvent -> {
        if (ConfirmDialog.typeYes("delete version history\n\u3000" + sourceTag)) {
          close();
          try {
            destroyGit();
          } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }
          reinvoke();
        }
      });
      jPopupMenu.add(jMenuItem);
    }
  }
}
