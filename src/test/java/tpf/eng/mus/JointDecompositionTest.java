// code by jph
package tpf.eng.mus;

import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.jnt.JointDecomposition;

class JointDecompositionTest {
  @Test
  void testSimple() {
    List<Relation> list = new LinkedList<>();
    list.add(Relation.live(3));
    list.add(Relation.nada);
    list.add(Relation.hold(7));
    list.add(Relation.kill(-5));
    list.add(Relation.jump(-2, 3));
    JointDecomposition jointDecomposition = new JointDecomposition(new Joint(list.stream()));
    jointDecomposition.print();
  }
}
