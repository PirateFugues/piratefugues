// code by jph
package tpf.plg;

import java.io.File;
import java.util.function.Supplier;

import javax.swing.ImageIcon;

import sys.gui.ComponentFactory;
import tpf.plg.cad.CadencePlugin;
import tpf.plg.cfg.ConfigPlugin;
import tpf.plg.cfg.StylePlugin;
import tpf.plg.cmp.RatingPlugin;
import tpf.plg.edt.EditorPlugin;
import tpf.plg.fug.FugalPlugin;
import tpf.plg.git.VersionPlugin;
import tpf.plg.inl.InlayPlugin;
import tpf.plg.key.KeyboardPlugin;
import tpf.plg.mus.CriteriaPlugin;
import tpf.plg.mus.MusedataPlugin;
import tpf.plg.pia.PianoPlugin;
import tpf.syn.sel.SelectorPlugin;

public enum Plugin {
  Editor(() -> new EditorPlugin()), //
  Inlay(() -> new InlayPlugin()), //
  Tower(() -> new TowerPlugin()), //
  Fugal(() -> new FugalPlugin()), //
  Piano(() -> new PianoPlugin()), //
  Keyboard(() -> new KeyboardPlugin()), //
  Public(() -> new PublicPlugin()), //
  Macro(() -> new MacroPlugin()), //
  Measure(() -> new MeasurePlugin()), //
  Selector(() -> new SelectorPlugin()), //
  Config(() -> new ConfigPlugin()), //
  Style(() -> new StylePlugin()), //
  Musedata(() -> new MusedataPlugin()), //
  Criteria(() -> new CriteriaPlugin()), //
  Cadence(() -> new CadencePlugin()), //
  Rating(() -> new RatingPlugin()), //
  Version(() -> new VersionPlugin()), //
  ; //
  // ---

  public final ImageIcon imageIcon = ComponentFactory.getIcon("plugin" + File.separator + "icon." + toString().toLowerCase() + ".png");
  public final Supplier<AbstractPlugin> supplier;

  private Plugin(Supplier<AbstractPlugin> supplier) {
    this.supplier = supplier;
  }
}
