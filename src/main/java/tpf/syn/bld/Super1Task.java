// code by jph
package tpf.syn.bld;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Set;

import ch.alpine.sonata.Link;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.tensor.ext.Integers;
import sys.mat.IntRange;
import sys.mat.IntegerMath;
import tpf.eng.mod.ScoreModel;
import tpf.prj.Super1SetProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.prj.bas.TrackingBase;
import tpf.syn.InlayBuffer;
import tpf.syn.tan.TangentsVoice;
import tpf.utl.fac.PitchDeltaEncoder;

public class Super1Task extends InlayTask {
  /** install at least 4 consecutive notes */
  static final int motif_min_count = 4;
  // ---
  private static final Set<Condition> conditionsAllowed = EnumSet.of( //
      // Condition.Order0Mod,
      Condition.Order0Raw, //
      // Condition.Tracking, // not sure
      Condition.Crossing, Condition.Hovering, Condition.Handling, //
      Condition.Instance);
  // ---
  final boolean anteOnly;
  final Super1SetProjection super1SetProjection;
  final ProjectionAttributes projectionAttributes;

  public Super1Task(ScoreModel scoreModel) {
    super(scoreModel);
    // ---
    anteOnly = scoreModel.inlayBuilder.anteOnly;
    // ---
    super1SetProjection = (Super1SetProjection) scoreModel.conditionMap.get(Condition.Super1Set);
    projectionAttributes = scoreModel.getProjectionAttributesCopy();
  }

  @Override
  protected void compute(final ScoreArray scoreArray, final int ticks, List<Integer> myFreeAt, List<InlayBuffer> inlayBuffers) {
    ScoreImages scoreImages = new ScoreImages(myScore, scoreArray, null);
    NavigableSet<ScoreEntry> existingHits = scoreArray.getHitEntries();
    TrackingBase trackingBase = Conditioner.getInstance().getTrackingBase();
    final int modus_ticks = myScore.division.valueAtSafe(myScore.period);
    List<TangentsVoice> tangentsVoices = new ArrayList<>(scoreModel.tangentsScorePlain.tangentsVoices);
    for (TangentsVoice tangentsVoice : tangentsVoices) {
      for (Entry<Integer, Torrent> entry : tangentsVoice.voice.navigableMap.entrySet()) {
        int offset = entry.getKey();
        Torrent torrent = entry.getValue();
        final int list_size = torrent.list.size();
        for (int start : IntRange.positive(Math.max(0, list_size - motif_min_count + 1))) {
          final List<Note> list = torrent.list.subList(start, list_size);
          Note note0 = list.get(0);
          if ((ticks - offset) % modus_ticks == 0) {
            int ticks1 = ticks + note0.ticks();
            int delta0 = list.get(1).tone().pitch() - note0.tone().pitch();
            Collection<Relation> collection = super1SetProjection.navigableMap.get(ticks1);
            if (collection != null)
              for (Relation relation : collection) {
                if (relation.isLink(Link.JUMP) && relation.integer1 == delta0) {
                  List<Relation> relations = propagate(ticks, relation.pitchAnte(), list);
                  if (relations != null) {
                    Torrent myInsert = PitchDeltaEncoder.relative(relations, scoreModel.myScore.keySignature.dodecatonicScale());
                    for (int index : IntRange.positive(myInsert.list.size()))
                      myInsert.list.get(index).setTicks(list.get(index).ticks());
                    // System.out.println(myInsert.myList);
                    for (int voice : IntRange.positive(scoreModel.myScore.voices())) {
                      int total_max = myFreeAt.get(voice);
                      // prior, transpose was not compensated
                      PitchRange pitchRange = scoreModel.clefBoundsModel.getPitchRange(myScore.voices.get(voice).clef);
                      for (Torrent clone : allTransposes(myInsert, total_max, pitchRange)) {
                        scoreArray.set(voice, ticks, clone);
                        boolean pass = true;
                        final int length = clone.ticks();
                        for (Condition condition : conditionsAllowed)
                          if (inlayBuilder.conditionSet.contains(condition)) {
                            Projection projection = condition.getProjection(projectionAttributes);
                            projection.update(scoreImages, ticks, ticks + length);
                            pass &= projection.pass();
                          }
                        if (pass && inlayBuilder.conditionSet.contains(Condition.Tracking))
                          pass &= trackingBase.isAccepted(scoreArray, ticks, existingHits); // !? very inefficient
                        // ---
                        scoreArray.clear(voice, ticks, length);
                        if (pass)
                          inlayBuffers.get(voice).add(clone);
                      }
                    }
                  }
                }
              }
          }
          offset += note0.ticks();
          if (anteOnly && ticks < offset)
            break;
        }
      }
    }
  }

  List<Relation> propagate(int ticks, final int pitch0, List<Note> list) {
    List<Relation> relations = PitchDeltaEncoder.relative(pitch0, list);
    // no need to test the first one
    if (!super1SetProjection.navigableMap //
        .get(ticks + list.get(0).ticks()) //
        .contains(relations.get(0)))
      throw new RuntimeException();
    int index = 0;
    while (index < relations.size()) {
      ticks += list.get(index).ticks();
      Relation relation = relations.get(index);
      Collection<Relation> collection = super1SetProjection.navigableMap.get(ticks);
      if (collection == null || !collection.contains(relation))
        break;
      ++index;
    }
    if (motif_min_count <= index)
      return relations.subList(0, index);
    return null;
  }

  static List<Torrent> allTransposes(Torrent torrent, int ticks_max, PitchRange pitchRange) {
    List<Torrent> list = new ArrayList<>();
    int pitch = torrent.list.get(0).tone().pitch();
    final int octave = 12;
    int min = IntegerMath.findMin(pitch, octave, pitchRange.min());
    int max = StaticHelper.findMax(pitch, octave, pitchRange.max());
    for (int target = min; target <= max; target += octave) {
      int delta = target - pitch;
      Integers.requireEquals(delta % octave, 0);
      delta /= octave;
      Torrent myClone = new Torrent();
      int ticks = 0;
      for (Note note : torrent.list) {
        Note myNew = note.cloneTransposeByOctave(delta);
        ticks += myNew.ticks();
        if (!pitchRange.isInside(myNew.tone().pitch()) || ticks_max < ticks)
          break;
        myClone.list.add(myNew);
      }
      if (motif_min_count <= myClone.list.size())
        list.add(myClone);
    }
    return list;
  }
}
