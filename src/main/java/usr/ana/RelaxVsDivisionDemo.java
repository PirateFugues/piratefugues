// code by jph
package usr.ana;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.Division;
import ch.alpine.sonata.Divisions;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Rhythm;
import tpf.cfg.TpfLocal;
import tpf.dat.Musedata;
import tpf.dat.TagIO;

enum RelaxVsDivisionDemo {
  ;
  public static void main(String[] args) {
    for (Musedata musedata : TpfLocal.INSTANCE.composers.fromString("Bach").getList())
      musedata.getTagStream().forEach(tag -> {
        Score score = TagIO.read(tag);
        final int measure = score.measure();
        if (measure % 3 == 0) {
          Division myOriginal = score.division;
          // System.out.println(myTag + " " + myOriginal + " <---- ORIGINAL ");
          int min = Integer.MAX_VALUE;
          List<Division> myBest = new LinkedList<>(); // to prevent warning
          StringBuilder myStringBuffer = new StringBuilder();
          for (Division myDivision : Divisions.all(measure)) {
            score = TagIO.read(tag);
            score.division = myDivision;
            int cmp = Rhythm.relax(score);
            if (cmp < min) {
              min = cmp;
              myBest = new LinkedList<>();
            }
            if (cmp == min)
              myBest.add(myDivision);
            myStringBuffer.append(tag + " " + myDivision + " " + cmp + "\n");
          }
          if (!myBest.contains(myOriginal)) {
            System.out.println(tag + " " + myOriginal + " <---- ORIGINAL ");
            System.out.println(myBest);
            System.out.println("FAIL");
            System.out.println(myStringBuffer.toString());
          }
        }
      });
  }
}
