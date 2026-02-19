// code by jph
package tpf.syn.sel;

import java.security.SecureRandom;
import java.util.Map.Entry;
import java.util.random.RandomGenerator;

import sys.dat.PartitionMap;
import tpf.prj.cmp.Rating;
import tpf.prj.cmp.RatingResult;
import tpf.syn.Tower;

public class RandomBestSelector extends WeightedSelector {
  private final RandomGenerator random = new SecureRandom();

  public RandomBestSelector() {
    for (Rating rating : Rating.values())
      weights.put(rating, manager.getDouble(rating.toString(), 0));
  }

  @Override
  public int getFavorite(Tower myTower) {
    PartitionMap partitionMap = new PartitionMap();
    int total = 0;
    int index = 0;
    for (double myDouble : weights.values()) {
      total += Math.max(1, myDouble * 100);
      partitionMap.navigableMap.put(total, ++index);
    }
    int rand = (int) (Math.random() * total);
    Rating rating = Rating.values()[partitionMap.getOrdinal(rand)];
    RatingResult ratingResult = myTower.ratingMap.get(rating);
    // for (count = 0; count < myRatingResult.myArrayEval.length; ++count)
    // if (myRatingResult.myArrayEval[count] != myRatingResult.myArrayEval[0])
    // break;
    // Integer myInteger = myRatingResult.myDistribution.higher(0);
    // int count = myInteger == null ? myRatingResult.length : myInteger;
    int count = ratingResult.distribution_higherKey(0);
    // System.out.println(count + " " + );
    return ratingResult.mapIndex[random.nextInt(count)];
  }

  @Override
  public void updateWeights() {
    // n.a.
  }

  @Override
  public void manifest() {
    manager.clear();
    for (Entry<Rating, Double> entry : weights.entrySet())
      manager.setProperty(entry.getKey().toString(), "" + entry.getValue());
    manager.manifest();
  }

  @Override
  public Selector getSelector() {
    return Selector.RANDOM;
  }
}
