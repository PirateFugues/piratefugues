// code by jph
package usr.dat.jrp;

import java.io.File;

import sys.ProcessManager;

/** uses MuseScore file conversion to standardize/clean up xml files */
class JosquinCleanup {
  JosquinProject myJosquinProject = new JosquinProject();

  void report() {
    System.out.println("original  : " + myJosquinProject.streamOriginalXmlFiles().count());
    System.out.println("translate : " + myJosquinProject.streamOriginalXmlFiles().count());
  }

  void visitAll() {
    myJosquinProject.streamOriginalXmlFiles() //
        .parallel() //
        .forEach(this::mscore);
  }

  void mscore(File myFile) {
    try {
      System.out.println(myFile);
      ProcessBuilder myProcessBuilder = new ProcessBuilder("/usr/bin/mscore", myFile.getName(), "-o", "../mscore/" + myFile.getName());
      ProcessManager myProcessManager = new ProcessManager(myProcessBuilder);
      myProcessManager.setSilent();
      myProcessManager.executeSafeWaitFor(myFile);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  public static void main(String[] args) {
    JosquinCleanup myJosquinCleanup = new JosquinCleanup();
    myJosquinCleanup.report();
    // myJosquinCleanup.myJosquinProject.limit = 20;
    // myJosquinCleanup.visitAll();
  }
}
