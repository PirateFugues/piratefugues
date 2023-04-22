// code by jph
package tpf.plg.fug;

import java.awt.Graphics2D;

import tpf.gui.row.StackBuilderRow;
import tpf.syn.bld.FugalBuilder;

class FugalBuilderRow extends StackBuilderRow {
  final FugalBuilder fugalBuilder;

  FugalBuilderRow(FugalBuilder fugalBuilder) {
    super(fugalBuilder);
    // ---
    this.fugalBuilder = fugalBuilder;
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    if (fugalBuilder.seedSet.isEmpty()) {
      showMessage(graphics, "seed set empty");
    }
  }
}
