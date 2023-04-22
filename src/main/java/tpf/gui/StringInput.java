// code by jph
package tpf.gui;

import java.util.NavigableMap;

import tpf.plg.AbstractPlugin;

public abstract class StringInput {
  private final NavigableMap<Integer, String> navigableMap;
  // ---
  private int ticks_text;
  private StringInputDialog stringInputDialog = null;

  public StringInput(NavigableMap<Integer, String> navigableMap) {
    this.navigableMap = navigableMap;
  }

  public abstract String getLabel(int ticks);

  public abstract AbstractPlugin getAbstractPlugin();

  public abstract Integer followUp(int ticks);

  public abstract void changedEvent();

  public final void setQueryAt(int mouse_ticks) {
    ticks_text = mouse_ticks;
    if (!isVisible()) {
      stringInputDialog = new StringInputDialog(false) {
        @Override
        public void textAction(String string) {
          String output = string.trim();
          if (output.isEmpty())
            navigableMap.remove(ticks_text);
          else
            navigableMap.put(ticks_text, output);
          changedEvent();
          // ---
          Integer myInteger = followUp(ticks_text);
          if (myInteger == null) {
            stringInputDialog.shutdown();
          } else {
            int ticks = myInteger;
            getAbstractPlugin().ensureVisible(ticks);
            ticks_text = ticks;
            updateTextInput();
          }
        }

        @Override
        public void dialogClosed() {
          stringInputDialog = null;
        }
      };
    }
    updateTextInput();
  }

  public final boolean isVisible() {
    return stringInputDialog != null;
  }

  public final int getTicksText() {
    return ticks_text;
  }

  private void updateTextInput() {
    final String myString;
    if (navigableMap.containsKey(ticks_text))
      myString = navigableMap.get(ticks_text);
    else if (navigableMap.lowerKey(ticks_text) != null)
      myString = navigableMap.lowerEntry(ticks_text).getValue();
    else
      myString = "";
    int pix = getAbstractPlugin().jViewport.getLocationOnScreen().x;
    pix += ticks_text * getAbstractPlugin().getTicks_unit();
    pix -= getAbstractPlugin().jViewport.getViewRect().x;
    stringInputDialog.setLabel(getLabel(ticks_text));
    stringInputDialog.setText(myString);
    stringInputDialog.setPointX(pix);
    stringInputDialog.requestFocus();
  }

  public void destroy() {
    if (stringInputDialog != null)
      stringInputDialog.shutdown();
  }
}
