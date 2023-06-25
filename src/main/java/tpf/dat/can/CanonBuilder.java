// code by jph
package tpf.dat.can;

import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.enc.Encoding;

public enum CanonBuilder {
  ;
  /** minimum number of books available by composer to form a canon */
  public static final int canon_threshold = 4; // magic const

  static void anyWith(Encoding encoding) {
    Canon canon = new Canon("Format" + encoding);
    canon.musedataSet.clear();
    for (Musedata musedata : Musedatas.allValues()) {
      boolean myBoolean = musedata.getTagStream().anyMatch(tag -> tag.getEncoding().equals(encoding));
      if (myBoolean)
        canon.musedataSet.add(musedata);
    }
    canon.isSynthetic = true;
    canon.manifest();
  }

  static void byComposer(Composer composer) {
    Canon myCanon = new Canon("Composer" + composer.getName());
    myCanon.musedataSet.clear();
    myCanon.musedataSet.addAll(composer.getList());
    myCanon.isSynthetic = true;
    myCanon.manifest();
  }

  public static void manifestAll() {
    Encoding.IMPORTABLE.forEach(CanonBuilder::anyWith);
    // ---
    for (Composer composer : TpfLocal.INSTANCE.composers.allValues())
      if (canon_threshold <= composer.getList().size())
        byComposer(composer);
  }
}
