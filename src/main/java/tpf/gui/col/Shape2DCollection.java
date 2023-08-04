// code by jph
package tpf.gui.col;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

public class Shape2DCollection implements Iterable<Shape2DObject> {
  private final Collection<Shape2DObject> collection = new LinkedList<>();

  private List<Shape2DObject> contains(Point2D point2D) {
    List<Shape2DObject> list = new ArrayList<>();
    for (Shape2DObject shapeObject : collection) {
      if (shapeObject.shape.contains(point2D)) {
        list.add(shapeObject);
      }
    }
    return list;
  }

  public Optional<Shape2DObject> findFirst(Point2D point2D) {
    return contains(point2D).stream() //
        .findFirst();
  }

  public void add(Shape2DObject shapeObject) {
    collection.add(shapeObject);
  }

  public void clear() {
    collection.clear();
  }

  @Override
  public Iterator<Shape2DObject> iterator() {
    return collection.iterator();
  }
}
