// code by jph
package tpf.syn.var;

import tpf.eng.sca.Scale;

abstract class ScalarVariation implements AbstractVariation {
  final Scale scale;

  ScalarVariation(Scale scale) {
    this.scale = scale;
  }
}
