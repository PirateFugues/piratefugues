// code by jph
package sys;

import java.io.File;
import java.util.Date;

// TODO TPF class should be remodeled
public enum BuildInfo {
  INSTANCE;
  // ---
  private static final String KEY = "Timestamp";
  // ---
  private final File file = new File("src", getClass().getCanonicalName().replace('.', File.separatorChar) + ".java");
  private final Manager manager = new Manager(getClass());

  private BuildInfo() {
    if (isDevelopmentVersion()) {
      manager.setProperty(KEY, "" + new Date());
      manager.manifest();
    }
  }

  public final boolean isDevelopmentVersion() {
    return file.exists();
  }

  public String getTimestamp() {
    return manager.getString(KEY, "unknown");
  }
}
