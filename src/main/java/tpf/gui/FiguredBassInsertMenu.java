package tpf.gui;

import java.awt.Color;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.col.Colors;
import sys.gui.StandardMenu;
import sys.mat.IntRange;
import tpf.eng.Diatone;
import tpf.eng.Diatones;
import tpf.eng.Figure;
import tpf.eng.FiguredBass;
import tpf.eng.FiguredTones;
import tpf.eng.Suffix;
import tpf.eng.Tone;
import tpf.eng.dia.Hepta;
import tpf.eng.sca.KeySignature;

public abstract class FiguredBassInsertMenu extends StandardMenu {
  final KeySignature keySignature;
  final FiguredBass figuredBass;
  final Tone base;

  /** @param figuredBass can be null
   * @param keySignature */
  public FiguredBassInsertMenu(KeySignature keySignature, FiguredBass figuredBass, Tone base) {
    this.keySignature = keySignature;
    this.figuredBass = figuredBass == null ? new FiguredBass() : figuredBass;
    this.base = base;
  }

  @Override
  protected void design(JPopupMenu jPopupMenu) {
    FiguredTones figuredTones = new FiguredTones(keySignature, base);
    final Hepta hepta = keySignature.hepta;
    final int ivory_offset = base.diatone.ordinal();
    for (int number : Figure.VALID_RANGE.reversed()) {
      final int ivory = ivory_offset + number - 1;
      final Diatone diatone = Diatones.fromIvory(ivory);
      final Tone tone = hepta.getTone(ivory);
      JMenu jMenu = new JMenu(number + " " + tone.toIvoryAccidentalUnicode());
      for (int alter : new IntRange(-2, 2).getMaxInclusive()) {
        Hepta heptaItem = hepta.withModified(diatone, alter);
        if (heptaItem.isMonotonous()) {
          Tone myAlter = Tone.from(ivory, alter);
          final boolean inHepta = tone.equals(myAlter);
          final boolean inScale = keySignature.chromaticScale().containsTone(myAlter);
          // myKeySignature.myHepta.
          // ;
          int alter_delta = alter - tone.alter;
          Figure figure = new Figure(number, Suffix.fromDelta(alter_delta));
          JMenuItem jMenuItem = new JMenuItem( //
              figure + "  " + //
                  figuredTones.getConventionalString(figure) + "  " + //
                  myAlter.toIvoryAccidentalUnicode()
          // + " " + myHeptaItem.toString() //
          );
          {
            if (!inScale)
              jMenuItem.setForeground(Color.gray);
          }
          {
            if (inHepta)
              jMenuItem.setBackground(Colors.activeItem);
          }
          jMenuItem.addActionListener(myActionListener -> {
            figuredBass.insert(figure);
            selectedAction(figuredBass);
          });
          jMenu.add(jMenuItem);
        }
      }
      jPopupMenu.add(jMenu);
    }
  }

  public abstract void selectedAction(FiguredBass figuredBass);
}
