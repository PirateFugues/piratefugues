// code by jph
package tpf.gui.row;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.util.NavigableMap;

import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.TextSubscriber;
import tpf.gui.MeasureCounter;
import tpf.gui.StringInput;
import tpf.gui.ttf.LyricsFonts;
import tpf.plg.AbstractPlugin;

public class TextRow extends BuilderRow {
  TextSubscriber textSubscriber = new TextSubscriber() {
    @Override
    public void textChanged() {
      jComponent.repaint();
    }
  };
  final StringInput stringInput;

  public TextRow(ScoreModel scoreModel) {
    scoreModel.textSubscribers.add(textSubscriber);
    // ---
    NavigableMap<Integer, String> navigableMap = scoreModel.myScore.text;
    stringInput = new StringInput(navigableMap) {
      @Override
      public AbstractPlugin getAbstractPlugin() {
        return abstractPlugin;
      }

      @Override
      public Integer followUp(int ticks) {
        // this is not ideal
        // Entry<Integer, Note> myEntry = myScoreModel.myScore.myVoices.get(0).getHigherEntry(ticks);
        // return myEntry == null ? null : myEntry.getKey();
        return null;
      }

      @Override
      public String getLabel(int ticks) {
        MeasureCounter measureCounter = scoreModel.getMeasureCounter();
        return "text at " + measureCounter.locationString(ticks) + " (" + ticks + ")";
      }

      @Override
      public void changedEvent() {
        jComponent.repaint();
      }
    };
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    renderMeasureHelper(graphics, graphics.getColor());
    // ---
    setTextFont(graphics, LyricsFonts.getDefault());
    renderLyrics(graphics, scoreModel.myScore.text, -1, true);
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    NavigableMap<Integer, String> navigableMap = scoreModel.myScore.text;
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      stringInput.setQueryAt(mouse_ticks);
      break;
    case MouseEvent.BUTTON3:
      if (navigableMap.remove(mouse_ticks) != null)
        jComponent.repaint();
      break;
    }
  }

  @Override
  protected boolean hasDragCapability() {
    return true;
  }
}
