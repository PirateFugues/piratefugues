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

public class ScShapeCollection implements Iterable<ScShapeObject> {
  private final Collection<ScShapeObject> collection = new LinkedList<>();

  private List<ScShapeObject> contains(Point2D point2D, Set<ScShapeType> set) {
    List<ScShapeObject> list = new ArrayList<>();
    for (ScShapeObject shapeObject : collection) {
      if (set.contains(shapeObject.shapeType) && shapeObject.shape.contains(point2D)) {
        list.add(shapeObject);
      }
    }
    Collections.sort(list);
    return list;
  }

  public Optional<ScShapeObject> findFirst(Point2D point2D, Set<ScShapeType> set) {
    return contains(point2D, set).stream() //
        .findFirst();
  }

  public void add(ScShapeObject shapeObject) {
    collection.add(shapeObject);
  }

  public void clear() {
    collection.clear();
  }

  @Override
  public Iterator<ScShapeObject> iterator() {
    return collection.iterator();
  }
}
