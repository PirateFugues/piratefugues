// code by jph
package usr.dat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

import sys.io.FileUtils;

class Dilbert {
  File dir = new File("/media/datahaki/media/download/Dilbert");

  Dilbert(String name) {
    File file = new File(dir, name + ".html");
    try (BufferedReader myBufferedReader = new BufferedReader(new FileReader(file))) {
      String myString;
      final String asdf = "<a itemprop=\"image\" class=\"img-comic-link\" href=\"http://dilbert.com/strip/";
      final int beg = asdf.length();
      while ((myString = myBufferedReader.readLine()) != null) {
        myString = myString.trim();
        if (myString.startsWith(asdf)) {
          final String myDate = myString.substring(beg, beg + 10);
          myString = myBufferedReader.readLine().trim();
          int index = myString.indexOf('/');
          myString = myString.substring(index + 1);
          int end = myString.indexOf('\"');
          myString = myString.substring(0, end);
          File myFile = new File(dir, name + "/" + myString);
          File myDest = new File(dir, "output/" + myDate + "_" + myString);
          if (myFile.isFile()) {
            // System.out.println(myFile);
            // System.out.println(myDest);
            // System.out.println("---");
            FileUtils.copyFileIfDifferent(myFile.toPath(), myDest.toPath());
          } else {
            System.out.println("PROBLEM!");
          }
        }
      }
      // myBufferedReader.close();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  public static void main(String[] args) {
    // for (int index : new IntRange(10))
    // new Dilbert("dilbert" + index);
    for (char myChar : new char[] { 'a', 'b', 'c', 'd', 'e' })
      new Dilbert("dilbert" + myChar);
  }
}
