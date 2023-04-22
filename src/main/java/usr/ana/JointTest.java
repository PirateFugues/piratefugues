// code by jph
package usr.ana;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import tpf.eng.mus.Joint;
import tpf.eng.mus.Relation;

public class JointTest {
  public static void main(String[] args) {
    Set<Integer> mySet = new HashSet<>(Arrays.asList(-5, 1, 0, 5));
    List<Joint> myList = new ArrayList<>();
    myList.add(new Joint(Arrays.asList(new Relation[] { Relation.live(3) }).stream()));
    myList.add(new Joint(Arrays.asList(new Relation[] { Relation.live(2) }).stream()));
    myList.add(new Joint(Arrays.asList(new Relation[] { Relation.jump(1, -2), Relation.hold(9) }).stream()));
    // myList.stream() //
    // // .flatMap(j -> new IntRange(-1, 2).stream().map(i -> j.transpose(i))) //
    // .map(j -> ((Joint) j).getList()) //
    // .forEach(System.out::println);
    myList.stream() //
        // .flatMap(j->mySet.stream().map(i->j.transpose(i))) //
        // .flatMap(j->Arrays.asList(new Joint[] {j,j}).stream()) //
        .flatMap(j -> Joint.crSt(j, mySet)) //
        .distinct() //
        .map(j -> j.getList()) //
        .forEach(System.out::println);
    // mySet.s
  }
}
