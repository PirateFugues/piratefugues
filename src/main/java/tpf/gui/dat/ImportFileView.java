// code by jph
package tpf.gui.dat;

import java.io.File;

import javax.swing.Icon;
import javax.swing.filechooser.FileView;

import eng.enc.ImportFileFilter;

public class ImportFileView extends FileView {
  @Override
  public Icon getIcon(File file) {
    if (ImportFileFilter.static_accept(file))
      return EncodingIcon.MAP.get(ImportFileFilter.getEncoding(file));
    return super.getIcon(file);
  }

  // @Override
  // public String getDescription(File myFile) {
  // return super.getDescription(myFile);
  // }
  @Override
  public String getTypeDescription(File file) {
    return ImportFileFilter.static_accept(file) ? ImportFileFilter.getEncoding(file) + " format" : super.getTypeDescription(file);
  }

  @Override
  public Boolean isTraversable(File file) {
    return !ImportFileFilter.static_accept(file);
  }
}
