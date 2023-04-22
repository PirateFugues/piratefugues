// code by jph
package tpf.eng.mod;

import java.util.HashMap;
import java.util.Map;

import sys.mat.MapOperations;

public class ClipboardMap<Type> {
  private Map<Integer, Type> storage = new HashMap<>();

  public void setContent(int beg, Map<Integer, Type> map) {
    storage.clear();
    MapOperations.translate(map, -beg, storage);
  }

  public void getContent(int beg, Map<Integer, Type> map) {
    MapOperations.translate(storage, beg, map);
  }
}
