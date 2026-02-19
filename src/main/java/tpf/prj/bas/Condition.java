// code by jph
package tpf.prj.bas;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Supplier;

import javax.swing.ImageIcon;

import ch.alpine.sonata.prj.bol.CrossingProjection;
import ch.alpine.sonata.prj.bol.HoveringProjection;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import tpf.gui.ComponentFactory;
import tpf.prj.ContainsProjection;
import tpf.prj.ExchangeProjection;
import tpf.prj.HandlingProjection;
import tpf.prj.InstanceProjection;
import tpf.prj.Order0RawProjection;
import tpf.prj.Order1DivProjection;
import tpf.prj.StalemateProjection;
import tpf.prj.Super1SetProjection;
import tpf.prj.TrackingProjection;

/** order of Conditions is according to display */
public enum Condition {
  // shown in number rows
  Order0Raw(() -> new Order0RawProjection()), // -> Order0J -> J-Prj -> Ti-Prj<Integer>
  Order1Div(() -> new Order1DivProjection()), // J-Prj -> Ti-Prj<Integer>
  Super1Set(() -> new Super1SetProjection()), // Ti-Prj<C<Rel>> content is used for inlay builder
  // aggregated
  Contains(() -> new ContainsProjection()), // B-Prj
  Tracking(() -> new TrackingProjection()), // SE-Prj voice based: 4-8 sequential notes
  Crossing(() -> new CrossingProjection()), // B-Prj depends on voice partition:
  Hovering(() -> new HoveringProjection()), // B-Prj depends on voice partition:
  Handling(() -> new HandlingProjection()), // B-Prj depends on voice partition: can be played by 2 hands on a piano
  // Bounding(() -> new BoundingProjection()), // B-Prj notes in clef range
  Instance(() -> new InstanceProjection()), // B-Prj chords in-sync with notes // TODO TPF rename Harmonic
  // Sevenish(() -> new SevenishProjection()), //
  Stalemate(() -> new StalemateProjection()), // SE-Prj<Boolean> alternative for/replacement of transition at SE exists?
  Exchange(() -> new ExchangeProjection()), // SE-Prj<Collection<Relation>> collect alternatives for/replacements of transition at SE
  ;

  // ---
  public static final Set<Condition> none = Collections.emptySet();
  public static final Set<Condition> scoremodelDefault = EnumSet.of( //
      Order0Raw, Order1Div, Super1Set, //
      Contains, //
      Tracking, //
      Crossing, Hovering, Handling, //
      // Bounding, //
      Instance,
      // Sevenish, //
      Stalemate, Exchange);
  public static final Set<Condition> numberRows = EnumSet.of( //
      Order0Raw, Order1Div, Super1Set);//
  public static final Set<Condition> matcherDefault = EnumSet.of( //
      // ORDER0RAW, ORDER1DIV, CONTAINS, // unfortunately not (yet) relative to KS
      // TRACKING,
      Crossing, Hovering, Handling
  // , Bounding
  );
  // ---
  private final Supplier<Projection> supplier;
  public final ImageIcon imageIcon; // = //

  private Condition(Supplier<Projection> supplier) {
    this.supplier = supplier;
    // mySupplier.get().getCondition();
    ImageIcon imageLoad = ComponentFactory.getIcon("condition/icon." + toString() + ".png");
    boolean missing = imageLoad.getIconWidth() < 0;
    //
    if (missing)
      System.out.println("icon missing " + toString());
    this.imageIcon = missing ? ComponentFactory.getIcon("icon.info.png") : imageLoad;
  }

  public Projection getProjection(ProjectionAttributes projectionAttributes) {
    Projection projection = supplier.get();
    projection.setAttributes(projectionAttributes);
    return projection;
  }

  /** function only used during initialization, for instance when loading the database
   * 
   * important: use getProjection(ProjectionAttributes) instead
   * 
   * @return */
  public Projection getProjection() {
    return getProjection(new ProjectionAttributes());
  }

  /** important check during initialization that function Projection::getCondition succeeds */
  static {
    for (Condition condition : values()) {
      Projection projection = condition.getProjection();
      if (!projection.getClass().getSimpleName().endsWith(Projection.class.getSimpleName()))
        throw new RuntimeException();
      getCondition(projection);
    }
  }

  /** code style is bad but the success of method is guaranteed in static Condition code
   * 
   * @return */
  public static final Condition getCondition(Projection projection) {
    final int length = "Projection".length();
    String string = projection.getClass().getSimpleName();
    return Condition.valueOf(string.substring(0, string.length() - length)); // remove "Projection" from name
  }
}
