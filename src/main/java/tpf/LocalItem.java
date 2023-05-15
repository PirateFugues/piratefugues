// code by jph
package tpf;

import java.io.File;
import java.io.FileFilter;
import java.util.EnumSet;
import java.util.Set;

import javax.swing.ImageIcon;

import sys.Manager;
import sys.OperatingSystem;
import sys.gui.ComponentFactory;

class SimpleFileFilter {
  static FileFilter existsMatches(String regex) {
    return new FileFilter() {
      @Override
      public boolean accept(File file) {
        return file.exists() // 
            && file.getName().matches(regex);
      }
    };
  }
}

public enum LocalItem {
  Database, //
  USER, //
  // ---
  Scores, //
  Transient, //
  Git, //
  Lilypond, //
  Pianoteq, //
  Lame, //
  ;

  // ---
  /** for tooltips, icons, weblinks */
  private static final Manager manager = new Manager(LocalItem.class);
  static final Set<LocalItem> configurable = EnumSet.of(Scores, Transient, Git, Lilypond, Pianoteq, Lame);
  private static final Set<LocalItem> required = EnumSet.of(Scores, Transient);
  private static final Set<LocalItem> files = EnumSet.of(Git, Lilypond, Pianoteq, Lame);

  String getDefault() {
    return manager.getString(toString() + "." + OperatingSystem.TYPE + ".default", "");
  }

  String getDescription() {
    return manager.getString(toString() + ".text", "");
  }

  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon(getIconString());
  }

  public String getIconString() {
    return manager.getString(toString() + ".icon", "");
  }

  String getWeblink() {
    return manager.getString(toString() + ".link", "");
  }

  String getToolTipText() {
    return toString() + " " + (files.contains(this) ? "file" : "folder");
  }

  static boolean isDriveRoot(File file) {
    return file.getParentFile() == null;
  }

  public FileFilter getFileFilter() {
    switch (this) {
    case Scores:
    case Transient:
      return new FileFilter() {
        @Override
        public boolean accept(File file) {
          return file.isDirectory() && !isDriveRoot(file);
        }
      };
    case Git:
      return SimpleFileFilter.existsMatches(OperatingSystem.getExecutable("git"));
    case Lilypond:
      return SimpleFileFilter.existsMatches(OperatingSystem.getExecutable("lilypond"));
    case Pianoteq:
      return SimpleFileFilter.existsMatches(OperatingSystem.getExecutable("Pianoteq \\d"));
    case Lame:
      return SimpleFileFilter.existsMatches(OperatingSystem.getExecutable("lame"));
    default:
      break;
    }
    return null;
  }

  public boolean isRequired() {
    return required.contains(this);
  }
}
