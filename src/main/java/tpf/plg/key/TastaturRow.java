// code by jph
package tpf.plg.key;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.Scale;
import ch.alpine.sonata.Tone;
import tpf.gui.key.BlackTaste;
import tpf.gui.key.Taste;
import tpf.gui.key.WhiteTaste;
import tpf.gui.row.AbstractRow;

abstract class TastaturRow extends AbstractRow {
  /** vector is ordered for drawing */
  private final List<Taste> tasteVector = new ArrayList<>();
  final List<Taste> tastePoints = new ArrayList<>();
  final NavigableMap<Integer, Taste> tasteMap = new TreeMap<>(); // pitch to taste
  private final int total_ivory;
  public KeyboardModel keyboardModel = null;

  TastaturRow(Ivory ivoryBeg, Ivory ivoryEnd) {
    Scale scale = KeySignature.C.dodecatonicScale();
    for (int ivory = ivoryBeg.ivory(); ivory <= ivoryEnd.ivory(); ++ivory) {
      Tone tone = scale.getTone(Ivory.from(ivory).white());
      addTaste(new WhiteTaste(tone, ivoryBeg));
    }
    total_ivory = ivoryEnd.ivory() - ivoryBeg.ivory() + 1;
    for (int pitch = ivoryBeg.white(); pitch <= ivoryEnd.white(); ++pitch) {
      Tone tone = scale.getTone(pitch);
      if (!tone.diatoneAlter().alter().isNeutral())
        addTaste(new BlackTaste(tone, ivoryBeg));
    }
    Collections.reverse(tastePoints);
  }

  private void addTaste(Taste taste) {
    tasteVector.add(taste);
    tastePoints.add(taste);
    tasteMap.put(taste.myTone.pitch(), taste);
  }

  protected final PitchRange getPitchCover() {
    return new PitchRange(tasteMap.firstKey(), tasteMap.lastKey() + 1);
  }

  protected void renderTastatur(Graphics2D graphics, Dimension dimension) {
    // final int cutoff = 20;
    // Color[] myColor = new Color[cutoff + 1];
    // for (int c0 = 0; c0 < myColor.length; ++c0)
    // myColor[c0] = new Color(255 - c0 * 255 / cutoff, 255 - c0 * 255 / cutoff, 255, 255);
    Font font = new Font(Font.DIALOG, Font.BOLD, 12);
    graphics.setFont(font);
    // PerformanceNode.push("renderTastatur");
    for (Taste taste : tasteVector) { // order matters
      int pitch = taste.myTone.pitch();
      taste.isPressed = keyboardModel.drawAsPressed(pitch);
      taste.allowLive = keyboardModel.allowedSet.contains(Relation.live(pitch));
      taste.allowHold = keyboardModel.allowedSet.contains(Relation.hold(pitch));
      // myTaste.myColorOverride = myKeyboardModel.myWeights.containsKey(pitch) ? myColor[(int) Math.floor(myKeyboardModel.myWeights.get(pitch) * cutoff)] :
      // null;
      taste.draw(graphics, total_ivory, dimension);
      // myTaste.pix_lo = myTaste.myRectangle.x;
      // myTaste.pix_hi = myTaste.myRectangle.x + myTaste.myRectangle.width;
    }
    // PerformanceNode.pop();
  }

  protected int getUpperX(int pitch) {
    Taste taste = tasteMap.get(pitch);
    int value = taste.rectangle.x + taste.rectangle.width;
    if (taste.myTone.diatoneAlter().alter().isNeutral() && tasteMap.containsKey(pitch + 1)) {
      taste = tasteMap.get(pitch + 1);
      value = taste.rectangle.x;
    }
    return value;
  }

  protected int getLowerX(int pitch) {
    Taste taste = tasteMap.get(pitch);
    int value = taste.rectangle.x;
    if (taste.myTone.diatoneAlter().alter().isNeutral() && tasteMap.containsKey(pitch - 1)) {
      taste = tasteMap.get(pitch - 1);
      value = taste.rectangle.x + taste.rectangle.width;
    }
    return value;
  }

  final Taste getTasteOver(Point point) {
    for (Taste taste : tastePoints)
      if (taste.contains(point))
        return taste;
    return null;
  }
}
