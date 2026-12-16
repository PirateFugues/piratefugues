// code by jph
package tpf.gui.dat;

import java.io.File;
import java.util.Optional;

import javax.swing.Icon;
import javax.swing.filechooser.FileView;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;

public class ImportFileView extends FileView {
  @Override
  public Icon getIcon(File file) {
    Optional<Encoding> optional = Encodings.INSTANCE.getEncoding(file.toPath());
    if (optional.isPresent())
      return EncodingIcon.MAP.get(optional.orElseThrow());
    return super.getIcon(file);
  }

  @Override
  public String getTypeDescription(File file) {
    Optional<Encoding> optional = Encodings.INSTANCE.getEncoding(file.toPath());
    return optional.isPresent() //
        ? optional.orElseThrow() + " format"
        : super.getTypeDescription(file);
  }

  @Override
  public Boolean isTraversable(File file) {
    Optional<Encoding> optional = Encodings.INSTANCE.getEncoding(file.toPath());
    return optional.isEmpty();
  }
}
