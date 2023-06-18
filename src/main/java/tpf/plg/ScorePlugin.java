// code by jph
package tpf.plg;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.swing.SpinnerLabel;
import tpf.HcSvntDracones;
import tpf.gui.row.ConditionRow;
import tpf.gui.row.NumberRow;
import tpf.gui.row.SelectionRow;
import tpf.plg.cad.ChordCoverageRow;
import tpf.plg.cad.ChordFilterRow;
import tpf.plg.cad.ChordRow;
import tpf.plg.cad.HeptaFilterRow;
import tpf.plg.edt.NoteEditor;
import tpf.prj.BooleanProjection;
import tpf.prj.TicksProjection;
import tpf.prj.bas.Condition;
import tpf.syn.bld.ConditionBuilder;

public abstract class ScorePlugin extends SheetPlugin {
  protected final void addStandardRows(ConditionBuilder conditionBuilder) {
    for (Condition condition : Condition.numberRows)
      if (scoreModel.conditionMap.containsKey(condition))
        addAbstractRow(new NumberRow(conditionBuilder, (TicksProjection<?>) scoreModel.conditionMap.get(condition)));
    // ---
    addAbstractRow(new HeptaFilterRow());
    List<ChordRow> list = Arrays.asList(new ChordCoverageRow(), new ChordFilterRow());
    list.forEach(chordRow -> addAbstractRow(chordRow));
    if (!HcSvntDracones.hasRoot())
      list.forEach(chordRow -> scoreModel.musedataVisitors.add(chordRow.musedataVisitor));
    // ---
    if (0 < scoreModel.conditionMap.values().stream() //
        .filter(projection -> projection instanceof BooleanProjection).count())
      addAbstractRow(new ConditionRow());
    // ---
    addAbstractRow(new SelectionRow(scoreModel.audioModel));
  }

  protected void appendNoteEditorSpinner() {
    SpinnerLabel<NoteEditor> spinnerLabel = SpinnerLabel.of(NoteEditor.values());
    spinnerLabel.addSpinnerListener(scoreModel::setNoteEditor);
    spinnerLabel.setValue(scoreModel.displayConfiguration.noteEditor);
    // mySpinnerLabel.setMenuHover(true);
    scoreModel.editorSubscribers.add(spinnerLabel::setValue);
    spinnerLabel.addToComponentReduced(jToolBar, new Dimension(75, 28), "type of action when note is clicked");
  }

  @Override
  public final int getTicks_unit(int zoom) {
    return getTicks_unit(zoom, scoreModel.myScore.measure());
  }

  public static int getTicks_unit(int zoom, int measure) {
    int myInt = 4;
    if (32 < measure)
      myInt = 3;
    if (64 < measure)
      myInt = 2;
    return (zoom + 3) * myInt - 2; // -2 was introduced only recently
  }

  public final boolean isVisible(int ticks) {
    Rectangle rectangle = jViewport.getViewRect();
    if (0 < rectangle.width) { // plugin is visible
      int pix = ticks * getTicks_unit();
      return rectangle.x <= pix && pix < rectangle.x + rectangle.width;
    }
    return true;
  }

  @Override
  public final void ensureVisible(int ticks) {
    if (!isVisible(ticks)) {
      int pix = ticks * getTicks_unit();
      Dimension dimension = initSizeBasedOnZoom(abstractFrame.zoom);
      if (pix < dimension.width) // to prevent flickering
        jViewport.setViewPosition(new Point(pix, jViewport.getViewRect().y));
    }
  }

  @Override
  public final int getSeparatorWidth() {
    return 16;
  }
}
