// code by jph
package tpf.gui.row;

import java.awt.Graphics2D;
import java.awt.event.MouseWheelEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.Stack;

import ch.alpine.sonata.Relation;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.eng.sub.StackSubscriber;
import tpf.syn.PitchOptions;
import tpf.syn.Tower;
import tpf.syn.bld.StackBuilder;
import tpf.syn.bld.TowerEvent;

// TODO TPF blank measures need to be added after tower is installed at end of score
class TowerRow extends TorrentRow implements StackSubscriber {
  private TowerEvent towerEvent = null;

  @Override
  public void beforeEmit() {
    // n.a.
  }

  @Override
  public void towerProgress(TowerEvent towerEvent) {
    this.towerEvent = towerEvent;
    jComponent.repaint();
  }

  @Override
  public void stackChanged(Stack<Tower> stack) {
    towerEvent = null;
  }

  protected TowerRow(Collection<VoiceModel> collection, StackBuilder stackBuilder) {
    super(collection);
    // ---
    stackBuilder.stackSubscribers.add(this);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    {
      int[] partition = getHeightPartition();
      int index = 0;
      for (VoiceModel voiceModel : voiceModelList) {
        int voice = voiceModel.getIndex();
        for (Tower tower : scoreModel.towerModel.myTowerMap.values())
          for (int c0 : IntRange.positive(tower.getTotalTicks())) {
            int size = tower.pitchOptions.getVariationsSize(voice, c0);
            if (0 < size) {
              graphics.setColor(size == 1 ? shading_single : shading_multi);
              graphics.fillRect((tower.ticks_offset + c0) * ticks_unit, partition[index], ticks_unit, partition[index + 1] - partition[index] - 1);
            }
          }
        ++index;
      }
    }
    // renderImpossible(myGraphics);
    // ---
    super.renderShapes(graphics);
    // ---
    final TowerEvent towerEvent = this.towerEvent;
    if (towerEvent == null) {
      for (Tower tower : scoreModel.towerModel.myTowerMap.values())
        aggregate(graphics, tower.ticks_offset, tower.pitchOptions);
    } else
      aggregate(graphics, towerEvent.ticksRange.min(), towerEvent.pitchOptions);
  }

  // joins variations for multi voice rows
  private void aggregate(Graphics2D graphics, int ticks_offset, PitchOptions pitchOptions) {
    if (pitchOptions != null)
      for (int count : IntRange.positive(pitchOptions.total_ticks)) {
        Set<Relation> set = new HashSet<>();
        for (VoiceModel voiceModel : voiceModelList) {
          int voice = voiceModel.getIndex();
          set.addAll(pitchOptions.getVariations(voice, count));
        }
        renderVariations(graphics, ticks_offset + count, set);
      }
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) { // -1 is up, 1 is down scroll
    super.mouseWheelMoved_Plain(mouseWheelEvent, mouse_ticks, wheelRotation); // to change pitch of notes when no tower is installed
    Tower tower = scoreModel.towerModel.getTowerOver(mouse_ticks);
    if (tower != null)
      if (tower.incrementSelection(getVoiceFromPointY(mouseWheelEvent).getIndex(), mouse_ticks, wheelRotation))
        scoreModel.towerModel.install(tower);
  }
}
