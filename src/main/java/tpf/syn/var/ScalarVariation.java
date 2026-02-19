// code by jph
package tpf.syn.var;

import ch.alpine.sonata.Scale;

abstract class ScalarVariation implements AbstractVariation {
  final Scale scale;

  ScalarVariation(Scale scale) {
    this.scale = scale;
  }
}
