// code by jph
package tpf.dat.cad;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.io.Import;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.can.Canon;
import tpf.gui.dat.MusedataProgressBar;

public class CadenceStatic extends CadenceBuilder {
  public static final Collection<Musedata> collection_default = new Canon(CadenceStatic.class.getSimpleName()).musedataSet;

  public static List<MusedataVisitor> getMusedataVisitors() {
    return List.of(new CadenceStatic(), new MusedataProgressBar());
  }

  private static final File FILE = LocalStatic.resourceLocator().sub("object").resolve(CadenceStatic.class.getSimpleName() + ".object").toFile();
  private static CadenceDatabase database;
  static {
    try {
      database = Import.object(FILE.toPath());
    } catch (Exception exception) {
      System.out.println("ObjectExchange.readObject(" + FILE + ", ...) error: " + exception.getMessage());
      System.out.println("building helper database...");
      MusedataIterator.over(collection_default, getMusedataVisitors());
      Scalar size = FriendlyFormat.of(FILE.length(), "B");
      System.out.println(CadenceStatic.class.getSimpleName() + " updated and stored " + size + ".");
    }
  }

  public static CadenceDatabase getDatabase() {
    return database;
  }

  @Override
  protected void close() {
    try {
      Export.object(FILE.toPath(), cadenceDatabase);
    } catch (IOException e) {
      // TODO TPF Auto-generated catch block
      e.printStackTrace();
    }
    database = cadenceDatabase;
  }
}
