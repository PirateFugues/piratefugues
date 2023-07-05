package tpf.cfg;

import tpf.dat.Composers;

public enum TpfLocal {
  INSTANCE;

  public final Composers composers = new Composers(GlobalSwitch.GLOBAL.getDataRoots());
}
