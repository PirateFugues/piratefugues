// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.Stack;

import sys.col.Colors;
import sys.col.HuePalette;
import sys.gui.ComponentFactory;
import sys.gui.SpinnerButton;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.Relation;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.sub.StackSubscriber;
import tpf.gui.GlobalSwitch;
import tpf.gui.TicksRange;
import tpf.syn.PitchOptions;
import tpf.syn.Tower;
import tpf.syn.bld.StackBuilder;
import tpf.syn.bld.TowerEvent;
import tpf.syn.ins.Instruction;

public class StackHeaderRow extends StaffHeaderRow implements StackSubscriber {
  protected final StackBuilder stackBuilder;
  final SpinnerButton spinnerButton;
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

  public StackHeaderRow(VoiceModel voiceModel, StackBuilder stackBuilder) {
    super(voiceModel);
    this.stackBuilder = stackBuilder;
    stackBuilder.stackSubscribers.add(this);
    // ---
    spinnerButton = new SpinnerButton(2) {
      @Override
      public void action(int value) {
        stackBuilder.voiceSpice.setVoiceBlock(voiceModel.getIndex(), value == 1);
        Tower tower = stackBuilder.stack_peek();
        if (tower == null) {
          // myJComponent.repaint();
          scoreModel.requestTickedRepaint();
        } else {
          tower.updateFilter(); // required when instructions are changed
          scoreModel.towerModel.install(tower); // used to be installTower
        }
      }
    };
    spinnerButton.jButton.setIcon(ComponentFactory.getIcon("icon.ngo_10.png"));
    spinnerButton.setValue(stackBuilder.voiceSpice.isBlocked(voiceModel.getIndex()) ? 1 : 0);
    spinnerButton.jButton.setBorderPainted(false);
    spinnerButton.jButton.setPreferredSize(new Dimension(16, 10)); // 8 + 1 * 2 ideally the preferred size is updated when zoom changes
    // ---
    jPanel.add("East", spinnerButton.jButton);
    // ---
    new InstructionControl(this) {
      @Override
      void setInstruction(int mouse_ticks, Instruction instruction) {
        boolean myBoolean = stackBuilder.manualSpice.setInstruction(mouse_ticks, voiceModel.getIndex(), instruction);
        if (myBoolean)
          fireChange(mouse_ticks);
      }

      @Override
      Instruction getInstruction(int mouse_ticks) {
        return stackBuilder.manualSpice.getInstruction(mouse_ticks, voiceModel.getIndex());
      }

      @Override
      public void setInstructionWithCtrl(int delta) {
        if (stackBuilder.beatSpice.increment(voiceModel.getIndex(), delta))
          updateInstructions();
      }
    };
  }

  private final void updateInstructions() {
    fireChange(scoreModel.towerModel.myTowerMap.isEmpty() ? 0 : scoreModel.towerModel.myTowerMap.firstKey());
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // renderTracking(myGraphics);
    int voice = voiceModel.getIndex();
    int height = jComponent_getSize().height;
    // ---
    // VoiceSpice; effectively there is just one BLOCKED state
    final boolean isBlocked = stackBuilder.voiceSpice.isBlocked(voice);
    if (isBlocked) {
      graphics.setColor(HuePalette.LUMA.getColor(0, 1, 1, .125));
      // final Color red = LumaPalette.default13.getColor(0, .75, .75, .333);
      // myGraphics.setPaint(new LinearGradientPaint( //
      // 0, 0, 0, height, new float[] { 0.f, 0.333f, 0.666f, 1.0f }, //
      // new Color[] { Colors.alpha064(Color.white), red, red, Colors.alpha064(Color.white) }));
      graphics.fill(abstractPlugin.jViewport_getViewRect());
    } else {
      // BeatSpice == periodic holds
      int depth = stackBuilder.beatSpice.getDepth(voice);
      int duration = scoreModel.myScore.division.valueAtSafe(scoreModel.myScore.division.maxDepth - depth);
      if (1 < duration) {
        TicksRange ticksRange = abstractPlugin.getTicksRange();
        graphics.setColor(Colors.alpha064(Color.lightGray));
        for (int ticks = Math.floorDiv(ticksRange.min, duration) * duration; //
            ticks < ticksRange.max; ticks += duration)
          graphics.fillRect(ticks_unit * (ticks + 1), 0, ticks_unit * (duration - 1), height);
      }
      // ---
      // manualSpice
      graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, height));
      NavigableMap<Integer, Instruction> navigableMap = //
          GlobalSwitch.debugFeaturesOn.isSelected() ? //
              stackBuilder.getTowerInstructions(0).instructionList.get(voice) : stackBuilder.manualSpice.voiceMap(voice);
      TicksRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) navigableMap.keySet());
      for (Entry<Integer, Instruction> entry : ticksRange.capMap(navigableMap).entrySet())
        renderInstruction(graphics, new ScoreEntry(entry.getKey(), voice), entry.getValue());
    }
    // ---
    graphics.setColor(Colors.alpha064(nada_insertionColor));
    TowerEvent towerEvent = this.towerEvent;
    if (towerEvent == null) {
      for (Tower tower : scoreModel.towerModel.myTowerMap.values())
        aggregate(graphics, tower.ticks_offset, tower.pitchOptions);
    } else
      aggregate(graphics, towerEvent.ticksRange.min, towerEvent.pitchOptions);
  }

  private void aggregate(Graphics2D graphics, int ticks_offset, PitchOptions pitchOptions) {
    if (pitchOptions != null) { // for some reason: fugal plugin == null
      int voice = voiceModel.getIndex();
      int height = jComponent_getSize().height;
      for (int c0 : new IntRange(pitchOptions.total_ticks)) {
        int ticks = ticks_offset + c0;
        Set<Relation> set = pitchOptions.getVariations(voice, c0);
        if (!set.isEmpty() && !set.contains(Relation.nada))
          graphics.fill3DRect(ticks * ticks_unit, 0, ticks_unit, height, false);
      }
    }
  }

  private void fireChange(int mouse_ticks) {
    Tower tower = scoreModel.towerModel.getTowerOver(mouse_ticks);
    if (tower != null) {
      // System.out.println(" \\- fireChange");
      tower.updateFilter(); // required when instructions are changed
      scoreModel.towerModel.install(tower); // used to be installTower
      // myVoiceModel.fireChange(myTower.ticks_offset, myTower.ticks_offset + myTower.getTotalTicks(), true); // this is probably not necessary
    } else {
      scoreModel.requestTickedRepaint();
      // myVoiceModel.fireChange(mouse_ticks, mouse_ticks); // causes repaint
    }
  }
}
