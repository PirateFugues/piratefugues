// code by jph
package tpf.syn.sel;

import java.util.Map.Entry;

import tpf.prj.cmp.Rating;

public class ConfigSelector extends ParetoSelector {
  public ConfigSelector() {
    for (Rating rating : Rating.values())
      weights.put(rating, manager.getDouble(rating.toString(), 0));
  }

  @Override
  public void updateWeights() {
    // nothing to do here, weight are controlled by human only
  }

  @Override
  public void manifest() {
    manager.clear();
    for (Entry<Rating, Double> myEntry : weights.entrySet())
      manager.setProperty(myEntry.getKey().toString(), "" + myEntry.getValue());
    manager.manifest();
  }

  @Override
  public Selector getSelector() {
    return Selector.CONFIG;
  }
}
