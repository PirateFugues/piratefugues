// code by jph
package sys;

import java.util.Locale;

public enum OperatingSystem {
  LINUX, //
  WINDOWS, //
  MAC_OS, //
  UNKNOWN, //
  ;
  /** http://stackoverflow.com/questions/228477/how-do-i-programmatically-determine-operating-system-in-java
   * @return */
  private static OperatingSystem establish() {
    String OS = System.getProperty("os.name", "generic").toLowerCase(Locale.ENGLISH);
    if ((OS.indexOf("mac") >= 0) || (OS.indexOf("darwin") >= 0)) {
      return MAC_OS;
    } else //
    if (OS.indexOf("win") >= 0) {
      return WINDOWS;
    } else //
    if (OS.indexOf("nux") >= 0) {
      return LINUX;
    }
    return UNKNOWN;
  }

  // TODO TPF access via function
  public static final OperatingSystem TYPE = establish();

  public static boolean isWindows() {
    return TYPE.equals(WINDOWS);
  }

  public static boolean isLinux() {
    return TYPE.equals(LINUX);
  }

  public static String getExecutable(String string) {
    switch (TYPE) {
    case WINDOWS:
      return string + ".exe";
    default:
      return string;
    }
  }
}
