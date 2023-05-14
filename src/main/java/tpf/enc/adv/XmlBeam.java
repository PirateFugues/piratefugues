// code by jph
package tpf.enc.adv;

enum XmlBeam {
  _begin, //
  _continue, //
  _end; //
  // ---

  @Override
  public String toString() {
    return name().substring(1);
  }
}
