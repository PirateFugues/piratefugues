// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;

import ch.alpine.bridge.col.HuePalette;
import ch.alpine.sonata.Division;
import ch.alpine.sonata.Metric;
import ch.alpine.sonata.ScoreEntry;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.plg.MeasurePlugin;
import tpf.plg.ScorePlugin;
import tpf.syn.ins.Instruction;

public class MeasureRow extends TickedRow {
  public static final Color measureHelperColor = ColorUtil.alpha128(Color.GRAY);
  // ---
  /** CheckBox is in a button group, deselection does not trigger actionListener */
  public List<JCheckBox> list = new ArrayList<>();
  Instruction[] instructions = new Instruction[Metric.measureMax];

  public MeasureRow(ScoreModel scoreModel, List<ButtonGroup> buttonGroups) {
    this.scoreModel = scoreModel;
    jPanel.setLayout(new GridLayout(1, scoreModel.myScore.voices()));
    for (VoiceModel voiceModel : scoreModel.voiceModelList) {
      JCheckBox jCheckBox = new JCheckBox();
      jCheckBox.setToolTipText("select as rhythm pattern for voice " + voiceModel.getIndex());
      jCheckBox.setBackground(HuePalette.LUMA.getColor(voiceModel.getIndex()));
      jCheckBox.addActionListener(_ -> {
        overrideMeasureSpice(voiceModel.getIndex());
        MeasurePlugin measurePlugin = (MeasurePlugin) abstractPlugin;
        measurePlugin.repaintPluginRows();
      });
      jCheckBox.setPreferredSize(new Dimension(20, 16));
      buttonGroups.get(voiceModel.getIndex()).add(jCheckBox);
      jPanel.add(jCheckBox);
      list.add(jCheckBox);
    }
    for (int ticks : IntRange.positive(instructions.length))
      instructions[ticks] = Instruction.NONE;
    // ---
    new InstructionControl(this) {
      @Override
      void setInstruction(int mouse_ticks, Instruction myInstruction) {
        if (0 <= mouse_ticks && mouse_ticks < scoreModel.myScore.measure()) {
          instructions[mouse_ticks] = myInstruction;
          for (VoiceModel voiceModel : scoreModel.voiceModelList)
            if (list.get(voiceModel.getIndex()).isSelected())
              overrideMeasureSpice(voiceModel.getIndex());
          // ---
          jComponent.repaint();
        }
      }

      @Override
      Instruction getInstruction(int mouse_ticks) {
        return instructions[mouse_ticks];
      }

      @Override
      void setInstructionWithCtrl(int delta) {
        // n.a.
      }
    };
  }

  public void updateFromDepth(int depth) {
    Division division = scoreModel.myScore.division;
    for (int ticks : IntRange.positive(instructions.length))
      instructions[ticks] = Instruction.HOLD;
    depth = Math.min(depth, division.maxDepth); // once condition is obsolete
    if (0 <= depth && depth <= division.maxDepth) {
      int delta = division.valueAtSafe(depth);
      for (int ticks = 0; ticks < division.measure; ticks += delta)
        instructions[ticks] = Instruction.NONE;
    }
  }

  public void overrideMeasureSpice(int voice) {
    if (!list.get(voice).isSelected())
      throw new RuntimeException("attempting to assign measure spice that is not selected!");
    // this is not used since MeasureSpice was deactivated :::
    // for (int ticks : new IntRange(myScoreModel.myScore.measure()))
    // myScoreModel.myMeasureSpice.setInstruction(voice, ticks, myInstructions[ticks]);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    final int measure = scoreModel.myScore.measure();
    Dimension dimension = jComponent_getSize();
    int height = dimension.height;
    ticks_unit = Math.min(Math.max(1, dimension.width / measure), ScorePlugin.getTicks_unit(abstractPlugin.zoom(), measure));
    int ticks_measure = ticks_unit * measure;
    boolean myBoolean = anySelected();
    if (myBoolean) {
      graphics.setColor(ColorUtil.alpha064(ColorUtil.GLOBAL.SELECTION));
      graphics.fill3DRect(0, 0, ticks_measure, height, true);
    }
    // ---
    graphics.setColor(measureHelperColor);
    renderMeasureHelper(graphics, new Rectangle(ticks_measure, height), 2);
    // ---
    graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, height));
    for (int ticks : IntRange.positive(measure))
      if (instructions[ticks] != Instruction.NONE)
        renderInstruction(graphics, new ScoreEntry(ticks, -1), instructions[ticks]); // ??? not sure
    // ---
    // BEGIN: terminating line
    graphics.setColor(Color.GRAY);
    graphics.drawLine(ticks_measure + 1, 0, ticks_measure + 1, height);
    // END: terminating line
  }

  boolean anySelected() {
    boolean myBoolean = false;
    for (JCheckBox jCheckBox : list)
      myBoolean |= jCheckBox.isSelected();
    return myBoolean;
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 12 + zoom;
    // return 16 + zoom;
  }
}
