// code by jph
package tpf.syn.sel;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import sys.mat.IntRange;
import tpf.prj.cmp.Rating;

public class StatusSelector extends ParetoSelector {
  public List<Emoticon> list = new ArrayList<>();
  public Emoticon active = null;
  // ShepardInterpolation<Emoticon> shepardInterpolation = new ShepardInterpolation<>() {
  // @Override
  // public double distance(Emoticon emoticon1, Emoticon emoticon2) {
  // double dx = emoticon1.valence - emoticon2.valence;
  // double dy = emoticon1.arousal - emoticon2.arousal;
  // return Math.hypot(dx, dy);
  // }
  // };

  public StatusSelector() {
    int total = manager.getInteger("Size", 0);
    for (int count : IntRange.positive(total)) {
      Emoticon emoticon = new Emoticon();
      emoticon.valence = manager.getDouble(count + ".valence", 0);
      emoticon.arousal = manager.getDouble(count + ".arousal", 0);
      for (Rating rating : Rating.values())
        emoticon.map.put(rating, manager.getDouble(count + "." + rating, 0));
      list.add(emoticon);
    }
    if (!list.isEmpty())
      try {
        active = list.get(0);
        active = list.get(manager.getInteger("Active", 0));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  /** @param point
   * @param size
   * @return true if active {@link Emoticon} was removed and thus weights need to be updated */
  public boolean removeClosest(Point point, double size) {
    Emoticon emoticon = getClosest(point, size);
    if (emoticon != null) {
      list.remove(emoticon);
      if (active == emoticon) {
        active = getClosest(point, size);
        return true;
      }
    }
    return false;
  }

  public Emoticon setClosest(Point point, double size) {
    Emoticon emoticon = getClosest(point, size);
    if (emoticon != null)
      emoticon.setLocation(point, size);
    return emoticon;
  }

  public Emoticon getClosest(Point point, double size) {
    Emoticon emoticon = new Emoticon();
    emoticon.setLocation(point, size);
    // double[] myDouble = shepardInterpolation.weights(list, emoticon);
    double[] myDouble = new double[] { 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1, 0.1 };
    int index = -1;
    double max = 0;
    for (int count : IntRange.positive(myDouble.length))
      if (max < myDouble[count]) {
        index = count;
        max = myDouble[count];
      }
    return index < 0 ? null : list.get(index);
  }

  @Override
  public void setWeight(Rating rating, double myDouble) {
    if (active != null) {
      active.map.put(rating, myDouble);
      updateWeights();
    }
  }

  @Override
  public void updateWeights() {
    if (active != null)
      weights.putAll(active.map);
  }

  @Override
  public void manifest() {
    int count = 0;
    manager.clear();
    for (Emoticon emoticon : list) {
      manager.setProperty(count + ".valence", "" + emoticon.valence);
      manager.setProperty(count + ".arousal", "" + emoticon.arousal);
      for (Entry<Rating, Double> myEntry : emoticon.map.entrySet())
        manager.setProperty(count + "." + myEntry.getKey(), "" + myEntry.getValue());
      ++count;
    }
    manager.setProperty("Size", "" + count);
    manager.setProperty("Active", "" + list.indexOf(active));
    manager.manifest();
  }

  @Override
  public Selector getSelector() {
    return Selector.STATUS;
  }
}
