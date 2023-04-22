// code by jph
package tpf.gui.eng;

import java.awt.Graphics2D;
import java.util.List;

import tpf.eng.Note;

class SingleBeam extends AbstractBeam {
  SingleBeam(AbstractRender abstractRender, RenderAttributes renderAttributes) {
    super(abstractRender, renderAttributes);
  }

  @Override
  protected void drawDuration(Graphics2D graphics, int ticks, List<Note> list) {
    for (Note note : list) {
      drawDuration(graphics, ticks, note);
      ticks += note.getTicks();
    }
  }

  @Override
  protected void drawFlagBeamStem(Graphics2D graphics, int ticks, List<Note> list) {
    for (Note note : list) {
      drawFlagStem(graphics, ticks, note);
      ticks += note.getTicks();
    }
  }
}
