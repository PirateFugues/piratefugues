// code by jph
package tpf.syn.sel;

import java.util.EnumMap;
import java.util.Map;

import sys.dat.Manager;
import tpf.cfg.LocalStatic;
import tpf.prj.cmp.Rating;

public abstract class WeightedSelector implements TowerSelector {
  protected final Manager manager = LocalStatic.INSTANCE.getUserManager(getClass());
  /** weights are between -1...1 */
  public Map<Rating, Double> weights = new EnumMap<>(Rating.class);

  public WeightedSelector() {
    for (Rating myRating : Rating.values())
      weights.put(myRating, 0.); // myManager.getDouble(myRating.toString(), 0)
  }

  public void setWeight(Rating myRating, double myDouble) {
    weights.put(myRating, myDouble);
  }

  public boolean canEditWeights() {
    return true;
  }

  public abstract void updateWeights();

  public abstract void manifest();

  public abstract Selector getSelector();
}
