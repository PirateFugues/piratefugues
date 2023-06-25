// code by jph
package usr.ana;

import java.util.LinkedList;
import java.util.List;

import eng.Division;
import eng.Divisions;
import tpf.cfg.TpfLocal;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dep.Score;
import tpf.utl.Rhythm;

enum RelaxVsDivisionDemo {
  ;
  public static void main(String[] args) {
    for (Musedata musedata : TpfLocal.INSTANCE.composers.fromString("Bach").getList())
      musedata.getTagStream().forEach(tag -> {
        Score score = ScoreIO.read(tag);
        final int measure = score.measure();
        if (measure % 3 == 0) {
          Division myOriginal = score.division;
          // System.out.println(myTag + " " + myOriginal + " <---- ORIGINAL ");
          int min = Integer.MAX_VALUE;
          List<Division> myBest = new LinkedList<>(); // to prevent warning
          StringBuilder myStringBuffer = new StringBuilder();
          for (Division myDivision : Divisions.all(measure)) {
            score = ScoreIO.read(tag);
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
