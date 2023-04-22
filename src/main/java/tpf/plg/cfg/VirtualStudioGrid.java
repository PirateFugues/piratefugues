// code by jph
package tpf.plg.cfg;

import java.awt.BorderLayout;

import tpf.HcSvntDracones;
import tpf.gui.row.AbstractRow;
import tpf.mid.vst.VirtualStudioChooser;

class VirtualStudioGrid extends AbstractRow {
  VirtualStudioGrid() {
    VirtualStudioChooser virtualStudioChooser = new VirtualStudioChooser(1);
    virtualStudioChooser.spinnerLabel.addSpinnerListener(myVirtualStudio -> HcSvntDracones.setVirtualStudio(myVirtualStudio));
    virtualStudioChooser.setSelected(HcSvntDracones.getVirtualStudio());
    jComponent.setLayout(new BorderLayout());
    jComponent.add("Center", virtualStudioChooser.jPanel);
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 58;
  }
}
