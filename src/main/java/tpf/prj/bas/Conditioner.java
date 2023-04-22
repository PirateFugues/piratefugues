// code by jph
package tpf.prj.bas;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import tpf.HcSvntDracones;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.eng.KeyMode;
import tpf.eng.Natur;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.syn.tan.TangentsBundle;
import tpf.syn.ten.TensionBundle;

public class Conditioner {
  private static Conditioner instance = new Conditioner();

  public static final Conditioner getInstance() {
    return instance;
  }

  public static ConditionerSubscriber overrideStatic() {
    return myConditioner -> instance = myConditioner;
  }

  /** only for eval purpose!
   * 
   * @param keyModeSet
   * @param naturSet
   * @param collection */
  public static void quickStaticBuild(Set<KeyMode> keyModeSet, Set<Natur> naturSet, Collection<Musedata> collection) {
    ConditionerBuild conditionerBuild = new ConditionerBuild(keyModeSet, naturSet);
    conditionerBuild.append(overrideStatic());
    List<MusedataVisitor> list = new LinkedList<>();
    list.addAll(HcSvntDracones.getMusedataVisitor()); // copy into new list
    list.add(conditionerBuild);
    MusedataIterator.over(collection, list);
  }

  public static void quickStaticEmpty() {
    ConditionerBuild conditionerBuild = new ConditionerBuild(EnumSet.noneOf(KeyMode.class), EnumSet.noneOf(Natur.class));
    conditionerBuild.append(overrideStatic());
    MusedataIterator.over(new HashSet<>(), Arrays.asList(conditionerBuild));
  }

  // ---
  final Set<Musedata> musedataSet = new HashSet<>();
  // ---
  private Map<Basis, ProjectionBase> conditionBaseMap = new EnumMap<>(Basis.class);
  public TangentsBundle tangentsBundle = new TangentsBundle();
  public TensionBundle tensionBundle = new TensionBundle();
  private ConditionerSummary conditionerSummary = null;
  // public Collection<Integer> myTransposeCollection = new HashSet<>();

  Conditioner() {
    for (Basis basis : Basis.values())
      conditionBaseMap.put(basis, basis.createProjectionBase());
  }

  public int size() {
    return tangentsBundle.size();
  }

  public ConditionerSummary getSummary() {
    if (conditionerSummary == null)
      conditionerSummary = new ConditionerSummary(this);
    return conditionerSummary;
  }

  ProjectionBase getProjectionBase(Basis basis) {
    return conditionBaseMap.get(basis);
  }

  Stream<ProjectionBase> getProjectionBaseStream() {
    return conditionBaseMap.values().stream();
  }

  // public JointBase getOrder0ModBase() {
  // return (JointBase) getProjectionBase(Basis.Order0Mod);
  // }
  public JointBase getOrder0RawBase() {
    return (JointBase) getProjectionBase(Basis.Order0Raw);
  }

  public Order1DivBase getOrder1DivBase() {
    return (Order1DivBase) getProjectionBase(Basis.Order1Div);
  }

  public TrackingBase getTrackingBase() {
    return (TrackingBase) getProjectionBase(Basis.Tracking);
  }

  public MomentumBase getMomentumBase() {
    return (MomentumBase) getProjectionBase(Basis.Momentum);
  }

  public Set<Musedata> getMusedataSet() {
    return Collections.unmodifiableSet(musedataSet);
  }

  public boolean contains(Musedata musedata) {
    return musedataSet.contains(musedata);
  }

  public boolean isEmpty() {
    return musedataSet.isEmpty();
  }
}
