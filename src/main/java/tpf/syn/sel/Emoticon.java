// code by jph
package tpf.syn.sel;

import java.awt.Point;
import java.util.EnumMap;
import java.util.Map;

import tpf.prj.cmp.Rating;

public class Emoticon {
  public double valence;
  public double arousal;
  public Map<Rating, Double> map = new EnumMap<>(Rating.class);

  public Emoticon() {
    for (Rating rating : Rating.values())
      map.put(rating, 0.);
  }

  public Point toPoint(double size) {
    return new Point((int) Math.round(size * 0.5 * (1 + valence)), (int) Math.round(size * 0.5 * (1 - arousal)));
  }

  public void setLocation(Point myPoint, double size) {
    valence = 2 * myPoint.x / size - 1;
    arousal = 1 - 2 * myPoint.y / size;
  }
}
