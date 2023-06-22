// code by jph
package tpf;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import mid.put.rmi.RuntimeMidiPut;
import tpf.cfg.LocalStatic;
import tpf.dat.MusedataIterator;
import tpf.dat.MusedataVisitor;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.eng.sub.CloseSubscriber;
import tpf.gui.dat.MusedataProgressBar;
import tpf.mid.vst.VirtualStudio;
import tpf.mid.vst.VirtualStudios;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;

public class HcSvntDracones {
  /** max number of tags selected that trigger auto load of db */
  static final int autoload_limit = 500;
  // ---
  // ObjProp: 1 string
  private static final Manager manager = LocalStatic.getUserManager(HcSvntDracones.class);
  private static final Map<Tag, TagModel> map = new ConcurrentHashMap<>();
  private static VirtualStudio virtualStudio = null;
  static ThePirateFugues thePirateFugues = null; // design is crappy

  public static boolean hasRoot() {
    return thePirateFugues != null;
  }

  public static void launchSingleton(Tag tag) throws IOException {
    HcSvntDracones.addFrames(tag);
  }

  public static void addFrames(Tag tag) throws IOException {
    standardFrames(fromTag(tag));
  }

  /** called by {@link ThePirateFugues}
   * 
   * @param tag
   * @return
   * @throws IOException */
  // TODO TPF function does two different things
  public static TagModel fromTag(final Tag tag) throws IOException {
    if (tag == null)
      throw new RuntimeException("tag is null");
    if (map.containsKey(tag))
      map.get(tag).frameGroup.requestFocus();
    else {
      Score score = ScoreIO.read(tag);
      return score == null ? null : TagModel.create(tag, score, Condition.scoremodelDefault);
    }
    return null;
  }

  public static void standardFrames(final TagModel tagModel) {
    tagModel.frameGroup.buildAll(tagModel);
    tagModel.opening(); // starts inlay builder
    tagModel.closeSubscribers.add(new CloseSubscriber() {
      @Override
      public void close() {
        map.remove(tagModel.sourceTag);
        // ---
        if (!hasRoot()) // no TPF master window available
          if (map.isEmpty()) // no other scores open
            shutdownPeripherals();
      }
    });
    if (hasRoot()) // thePirateFugues != null
      tagModel.musedataVisitors.addAll(thePirateFugues.pirateLogo.createMusedataVisitor());
    // ---
    if (Conditioner.getInstance().isEmpty())
      if (tagModel.musedataSet.stream().mapToLong(myMusedata -> myMusedata.getTagStream().count()).sum() <= autoload_limit)
        tagModel.runConditionerBuild(tagModel.musedataSet);
    // ---
    map.put(tagModel.sourceTag, tagModel);
  }

  public static List<MusedataVisitor> getMusedataVisitor() {
    return hasRoot() ? thePirateFugues.pirateLogo.createMusedataVisitor() : Arrays.asList(new MusedataProgressBar());
  }

  public static VirtualStudio getVirtualStudio() {
    if (virtualStudio == null) {
      virtualStudio = VirtualStudios.valueOf(manager.getString(VirtualStudio.class.getSimpleName(), "default"));
      if (virtualStudio == null) // <- at the moment, this can never happen
        virtualStudio = VirtualStudios.getDefault();
    }
    return virtualStudio;
  }

  public static void setVirtualStudio(VirtualStudio virtualStudio) {
    HcSvntDracones.virtualStudio = virtualStudio;
    manager.setProperty(VirtualStudio.class.getSimpleName(), virtualStudio.toString());
    manager.manifest();
  }

  /** closes all open scores; also used in order to open single new score */
  static void closeAllScoreModels() {
    map.values().stream().forEach(ScoreModel::close);
  }

  static void shutdownPeripherals() {
    RuntimeMidiPut.INSTANCE.shutdownMidiPut();
    // MidiOut.instance.shutdown();
    // in case conditioner is loading: abort
    MusedataIterator.noMoreVisits();
  }
}
