// code by jph
package tpf.dat.cad;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.io.Export;
import tpf.Local;
import tpf.LocalItem;
import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.gui.dat.MusedataProgressBar;

public class CadenceStatic extends CadenceBuilder {
  public static final Collection<Musedata> collection_default = new Canon(CadenceStatic.class.getSimpleName()).musedataSet;

  public static List<MusedataVisitor> getMusedataVisitors() {
    return Arrays.asList(new CadenceStatic(), new MusedataProgressBar());
  }

  private static final File file = new File(Local.getInstance().getBranch(LocalItem.Transient, "object"), CadenceStatic.class.getSimpleName() + ".object");
  private static CadenceDatabase database = (CadenceDatabase) ObjectExchange.readObject(file, null);
  static {
    if (database == null) { // built automatically if loading of object file fails
      System.out.println("building helper database...");
      MusedataIterator.over(collection_default, getMusedataVisitors());
      Scalar size = FriendlyFormat.of(file.length(), "B");
      System.out.println(CadenceStatic.class.getSimpleName() + " updated and stored " + size + ".");
    }
  }

  public static CadenceDatabase getDatabase() {
    return database;
  }

  @Override
  protected void close() {
    try {
      Export.object(file, cadenceDatabase);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    database = cadenceDatabase;
  }
}
