// code by jph
package tpf.syn.var;

import eng.Scale;

abstract class ScalarVariation implements AbstractVariation {
  final Scale scale;

  ScalarVariation(Scale scale) {
    this.scale = scale;
  }
}
