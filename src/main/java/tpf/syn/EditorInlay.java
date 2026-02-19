// code by jph
package tpf.syn;

import java.util.stream.Stream;

import ch.alpine.sonata.Torrent;
import tpf.plg.Plugin;

@Deprecated
public class EditorInlay extends Inlay {
  public EditorInlay(int offset, Stream<Torrent> stream) {
    super(offset, stream);
  }

  @Override
  public Plugin switchTo() {
    return Plugin.Editor;
  }
}
