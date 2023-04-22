// code by jph
package tpf.gui.dat;

import tpf.dat.Musedata;
import tpf.dat.Tag;

public interface TagSelector {
  /** @return selected {@link Tag} */
  Tag getSelectedTag();

  /** @param tag */
  void setSelectedTag(Tag tag);

  /** @param tag */
  void selectionPerformed(Tag tag);

  /** @return */
  Musedata getSelectedMusedata();
}
