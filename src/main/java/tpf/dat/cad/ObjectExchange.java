// code by jph
package tpf.dat.cad;

import java.io.File;

import ch.alpine.tensor.io.Import;

enum ObjectExchange {
  ;
  public static Object readObject(File file, Object object) {
    try {
      return Import.object(file);
    } catch (Exception myException) {
      System.out.println("ObjectExchange.readObject(" + file + ", ...) error: " + myException.getMessage());
      // myException.printStackTrace();
    }
    return object;
  }
}
