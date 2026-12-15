// code by jph
package tpf.plg.key;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.enc.NativeNoteFormat;
import tpf.eng.sub.SubscriberList;

/** shall not have an a priori pitch limitation */
public final class KeyboardModel {
  public static final Tone myLo = NativeNoteFormat.INSTANCE.parseTone("c-4");
  public static final Tone myHi = NativeNoteFormat.INSTANCE.parseTone("c4");
  // ---
  public Set<Relation> allowedSet = new HashSet<>();
  public Map<Integer, Long> pressed = new HashMap<>();
  public Joint joint = Joint.empty();
  private final Set<Integer> pressedExtra = new HashSet<>();
  public SubscriberList<KeyboardSubscriber> keyboardSubscribers = new SubscriberList<>();
  public SubscriberList<TastaturSubscriber> tastaturSubscribers = new SubscriberList<>();

  public KeyboardModel() {
    setAllowedRelation(null);
  }

  // /** is allowed to be null, in which case the previous configuration is preserved (relevant during playback) */
  public void setJoint1(Joint joint) {
    if (joint != null) {
      this.joint = joint;
      pressedExtra.clear();
      pressedExtra.addAll(joint.pitchPostUnsortedList());
    }
  }

  public void clearPressedAndJoint() {
    pressedExtra.clear();
    joint = Joint.empty();
  }

  /** @param collection when null allows all pitches */
  public void setAllowedRelation(Collection<Relation> collection) {
    allowedSet.clear();
    if (collection == null)
      for (int myInt = myLo.pitch(); myInt <= myHi.pitch(); ++myInt) {
        allowedSet.add(Relation.live(myInt));
        allowedSet.add(Relation.hold(myInt));
      }
    else
      allowedSet.addAll(collection);
    fireChange();
  }

  /** @param pitch */
  public void attemptPress(Link[] links, int pitch) {
    if (!pressed.containsKey(pitch)) {
      List<Relation> list = new LinkedList<>();
      for (Link link : links) {
        Relation relation;
        switch (link) {
        case LIVE:
          relation = Relation.live(pitch);
          break;
        case HOLD:
          relation = Relation.hold(pitch);
          break;
        case KILL:
          relation = Relation.kill(pitch);
          break;
        default:
          throw new RuntimeException();
        }
        if (allowedSet.contains(relation))
          list.add(relation);
      }
      if (!list.isEmpty()) {
        pressed.put(pitch, System.nanoTime());
        // System.out.println("attempt" + myPressed.get(pitch)+" "+myKeyboardSubscribers.size());
        for (KeyboardSubscriber keyboardSubscriber : keyboardSubscribers)
          keyboardSubscriber.pitchPressed(list);
        fireChange();
      }
    }
  }

  /** @param pitch */
  public void attemptLift(int pitch) {
    // inhibit does not prevent from lifting
    if (pressed.containsKey(pitch)) {
      long myLong = pressed.remove(pitch);
      long duration_ms = System.nanoTime() - myLong;
      duration_ms /= 1000000;
      for (KeyboardSubscriber keyboardSubscriber : keyboardSubscribers)
        keyboardSubscriber.pitchLifted(pitch, (int) duration_ms);
      fireChange();
    }
  }

  public void backwards() {
    for (KeyboardSubscriber keyboardSubscriber : keyboardSubscribers)
      keyboardSubscriber.backwards();
  }

  public boolean drawAsPressed(int pitch) {
    return pressed.containsKey(pitch) || pressedExtra.contains(pitch);
  }

  public void fireChange() {
    for (TastaturSubscriber tastaturSubscriber : tastaturSubscribers)
      tastaturSubscriber.configurationChanged();
  }
}
