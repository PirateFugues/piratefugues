// code by jph
package tpf.gui.col;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ShapeCollection implements Iterable<ShapeObject> {
  private final Collection<ShapeObject> collection = new LinkedList<>();

  private List<ShapeObject> contains(Point2D point2D, Set<ShapeType> set) {
    List<ShapeObject> list = new ArrayList<>();
    for (ShapeObject shapeObject : collection) {
      if (set.contains(shapeObject.shapeType) && shapeObject.shape.contains(point2D)) {
        list.add(shapeObject);
      }
    }
    Collections.sort(list);
    return list;
  }

  public Optional<ShapeObject> findFirst(Point2D point2D, Set<ShapeType> set) {
    return contains(point2D, set).stream() //
        .findFirst();
  }

  public void add(ShapeObject shapeObject) {
    collection.add(shapeObject);
  }

  public void clear() {
    collection.clear();
  }

  @Override
  public Iterator<ShapeObject> iterator() {
    return collection.iterator();
  }
}
