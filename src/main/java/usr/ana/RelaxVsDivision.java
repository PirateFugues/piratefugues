// code by jph
package usr.ana;

import java.util.LinkedList;
import java.util.List;

import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.eng.Division;
import tpf.eng.Divisions;
import tpf.eng.mus.Score;
import tpf.utl.Rhythm;

class RelaxVsDivision {
  public static void main(String[] args) {
    // Musedata myMusedata = Musedata.Misc_Buxtehude;
    for (Musedata myMusedata : Composer.fromString("Bach").getList())
      myMusedata.getTagStream().forEach(myTag -> {
        Score myScore = ScoreIO.read(myTag);
        final int measure = myScore.measure();
        if (measure % 3 == 0) {
          Division myOriginal = myScore.division;
          // System.out.println(myTag + " " + myOriginal + " <---- ORIGINAL ");
          int min = Integer.MAX_VALUE;
          List<Division> myBest = new LinkedList<>(); // to prevent warning
          StringBuilder myStringBuffer = new StringBuilder();
          for (Division myDivision : Divisions.all(measure)) {
            myScore = ScoreIO.read(myTag);
            myScore.division = myDivision;
            int cmp = Rhythm.relax(myScore);
            if (cmp < min) {
              min = cmp;
              myBest = new LinkedList<>();
            }
            if (cmp == min)
              myBest.add(myDivision);
            myStringBuffer.append(myTag + " " + myDivision + " " + cmp + "\n");
          }
          if (!myBest.contains(myOriginal)) {
            System.out.println(myTag + " " + myOriginal + " <---- ORIGINAL ");
            System.out.println(myBest);
            System.out.println("FAIL");
            System.out.println(myStringBuffer.toString());
          }
        }
      });
  }
}
