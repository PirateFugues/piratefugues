// code by jph
package tpf.gui.row;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class ShapeCollection {
  Collection<ShapeObject> collection = new LinkedList<>();

  private List<ShapeObject> contains(Point2D point2D, Set<ShapeType> set) {
    List<ShapeObject> list = new ArrayList<>();
    for (ShapeObject pathObject : collection) {
      if (set.contains(pathObject.shapeType) && pathObject.shape.contains(point2D)) {
        list.add(pathObject);
      }
    }
    Collections.sort(list);
    return list;
  }

  public ShapeObject getAt(Point2D point2D, Set<ShapeType> set) {
    List<ShapeObject> list = contains(point2D, set);
    return list.isEmpty() ? null : list.get(0);
  }
}
