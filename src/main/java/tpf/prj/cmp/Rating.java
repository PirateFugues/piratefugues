// code by jph
package tpf.prj.cmp;

import java.util.function.Function;

import tpf.syn.Tower;

public enum Rating {
  VoiceCoverage(myTower -> new VoiceCoverageRating(myTower), true, "rewards sound coverage"), //
  Actions(myTower -> new ActionRating(myTower), true, "rewards hits and alterations"), //
  UniqueChroma(myTower -> new UniqueChromaRating(myTower), true, "rewards non-doubling of chroma during each instance of time"), //
  Order0Raw(myTower -> new Order0RawRating(myTower), false, "rewards overtones that occur frequently in musedata selection"), //
  Order1Div(myTower -> new Order1DivRating(myTower), false, "rewards joints that occur frequently in musedata selection"), //
  // Super1Set(myTower -> new Super1SetRating(myTower), false, "rewards joints that have many super joints"), //
  Tracking(myTower -> new TrackingRating(myTower), false, "rewards short voice tracks that occur frequently in musedata selection"), //
  Momentum(myTower -> new MomentumRating(myTower), false, "rewards short chord sequences that occur frequently in musedata selection"), //
  Interlock(myTower -> new InterlockRating(myTower), true, "rewards when hits and holds occur at the same instant"), //
  Pitchlevel(myTower -> new PitchlevelRating(myTower), true, "in order to drift to higher or lower pitch range"), //
  Pitchrange(myTower -> new PitchrangeRating(myTower), false, "minimizes distance from pitch range of voices"), //
  Together(myTower -> new TogetherRating(myTower), true, "rewards low distance between adjacent pitch sets"), //
  Uniqueness(myTower -> new UniquenessRating(myTower), true, "rewards joints that appear for the first time in the score"), //
  BackwardsSymmetry(myTower -> new BacksymRating(myTower), false, "rewards backwards symmetry"), //
  // Library(myTower -> new LibraryRating(myTower), false, "rewards implementations of material from the motif library"),
  ;

  // ---
  private final Function<Tower, AbstractRating> function;
  public final boolean isInvertible;
  /** brief plain text description of rating */
  public final String string;

  private Rating(Function<Tower, AbstractRating> function, boolean isInvertible, String string) {
    this.function = function;
    this.isInvertible = isInvertible;
    this.string = string;
  }

  public RatingResult evaluate(Tower tower) {
    return new RatingResult(function.apply(tower));
  }
}
