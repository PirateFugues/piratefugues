// code by jph
package tpf.gui.win;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.Voice;
import sys.mat.IntRange;
import tpf.eng.mod.TagModel;
import tpf.eng.mod.VoiceModel;
import tpf.gui.MeasureCounter;
import tpf.gui.StringInput;
import tpf.gui.row.AbstractRow;
import tpf.gui.row.TickedRow;
import tpf.plg.AbstractPlugin;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.plg.ScrollablePlugin;

public class FrameGroup {
  public final List<AbstractFrame> list = new LinkedList<>();
  /** always initialized, only visible when needed */
  public final List<StringInput> stringInputs = new ArrayList<>();
  public boolean musedataRow_drag = false;

  public void destroy() {
    stringInputs.forEach(StringInput::destroy);
    // for (StringInput myStringInput : myStringInputs)
    // myStringInput.destroy();
    list.forEach(AbstractFrame::destroy);
    // for (AbstractFrame myAbstractFrame : myList)
    // myAbstractFrame.destroy();
    list.clear();
  }

  public void requestTicksVisible(int ticks) {
    for (AbstractFrame abstractFrame : list)
      abstractFrame.getAbstractPlugin().ensureVisible(ticks);
  }

  public void requestTickedRepaint() {
    for (AbstractFrame abstractFrame : list) {
      if (abstractFrame.getAbstractPlugin() instanceof ScrollablePlugin)
        abstractFrame.validateSize();
      for (AbstractRow abstractRow : abstractFrame.getAbstractPlugin().abstractRowList)
        if (abstractRow instanceof TickedRow)
          abstractRow.jComponent.repaint();
    }
  }

  public boolean isVisible() {
    return list.stream() //
        .filter(abstractFrame -> abstractFrame.jDialog.isVisible()) //
        .findAny() //
        .isPresent();
  }

  // TODO TPF design is NOT GOOD, since can be called multiple times
  public void buildAll(TagModel tagModel) {
    list.add(WindowType.macro.createAbstractFrame(tagModel));
    list.add(WindowType.library.createAbstractFrame(tagModel));
    AbstractFrame composerFrame = WindowType.composer.createAbstractFrame(tagModel);
    list.add(composerFrame);
    // ---
    tagModel.metaSubscribers.forEach(myMetaSubscriber -> myMetaSubscriber.changed(tagModel.myScore));
    // ---
    for (AbstractFrame abstractFrame : list) {
      if (!abstractFrame.getWindowName().equals("macro"))
        abstractFrame.jDialog.setVisible(true); // TODO TPF not very elegant
      // System.out.println("getInsets " + myAbstractFrame.myJDialog.getInsets());
      // System.out.println("getBounds " + myAbstractFrame.myJDialog.getBounds());
      // System.out.println("---");
    }
    // ---
    for (VoiceModel voiceModel : tagModel.voiceModelList) {
      // int voice = myVoiceModel.getIndex();
      Voice voice = voiceModel.voice;
      stringInputs.add(new StringInput(voice.lyric) {
        @Override
        public AbstractPlugin getAbstractPlugin() {
          return composerFrame.getAbstractPlugin();
        }

        @Override
        public Integer followUp(int ticks) {
          Entry<Integer, Note> entry = voice.getHigherEntry(ticks);
          return entry == null ? null : entry.getKey();
        }

        @Override
        public String getLabel(int ticks) {
          MeasureCounter measureCounter = tagModel.getMeasureCounter();
          return "lyric at " + measureCounter.locationString(ticks) + " (" + ticks + ")";
        }

        @Override
        public void changedEvent() {
          tagModel.requestTickedRepaint();
          // myJComponent.repaint();
        }
      });
    }
    // ---
    tagModel.fireChange(0, tagModel.myScore.ticks());
  }

  public void ensureVisible(Plugin plugin) {
    for (AbstractFrame abstractFrame : list)
      if (abstractFrame.abstractPlugins.containsKey(plugin))
        abstractFrame.setPlugin(plugin);
  }

  public void push(Plugin plugin) {
    for (AbstractFrame abstractFrame : list)
      if (abstractFrame.abstractPlugins.containsKey(plugin))
        abstractFrame.push(plugin);
  }

  public void pop(Plugin plugin) {
    for (AbstractFrame abstractFrame : list)
      if (abstractFrame.abstractPlugins.containsKey(plugin))
        abstractFrame.pop();
  }

  /** used by inlay search task
   * 
   * @return */
  public Optional<IntRange> getTicksRangeHint() {
    for (AbstractFrame abstractFrame : list)
      if (abstractFrame.getAbstractPlugin() instanceof ScorePlugin) // EditorPlugin, ConditionPlugin, ...
        return Optional.of(abstractFrame.getAbstractPlugin().getTicksRange());
    return Optional.empty();
  }

  public void requestFocus() {
    list.forEach(abstractFrame -> abstractFrame.jDialog.requestFocus());
  }

  public void manifest() {
    list.forEach(AbstractFrame::manifest);
  }
}
