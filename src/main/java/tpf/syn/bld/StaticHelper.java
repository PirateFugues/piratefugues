// code by jph
package tpf.syn.bld;

enum StaticHelper {
  ;
  /** @param ofs
   * @param mod
   * @param min
   * @return maximal s with s ==_mod ofs && s <= max */
  public static int findMax(int ofs, int mod, int max) {
    int value = ofs + Math.floorDiv(max - ofs, mod) * mod;
    if (max < value || value + mod <= max)
      throw new RuntimeException();
    return value;
  }
}
