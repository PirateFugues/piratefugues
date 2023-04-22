// code by jph
package tpf.enc;

import java.util.StringTokenizer;

import tpf.eng.mus.Dynamics;

/** valid for {@link Stage2Reader} */
class Stage2Dynamics {
  static Dynamics getFromLine(String myString) {
    final int length = myString.length();
    if (31 < length && !myString.substring(31, Math.min(33, length)).trim().isEmpty())
      return getDynamics(new StringTokenizer(myString.substring(31)).nextToken());
    return null;
  }

  private static Dynamics getDynamics(String myToken) {
    int[] myInt = new int[128];
    for (char myChar : myToken.toCharArray())
      ++myInt[myChar];
    if (myInt['m'] == 0) {
      switch (myInt['p']) {
      case 1:
        return Dynamics.p;
      case 2:
        return Dynamics.pp;
      case 3:
        return Dynamics.ppp;
      }
      switch (myInt['f']) {
      case 1:
        return Dynamics.f;
      case 2:
        return Dynamics.ff;
      case 3:
        return Dynamics.fff;
      }
    } else {
      if (myInt['p'] == 1)
        return Dynamics.mp;
      if (myInt['f'] == 1)
        return Dynamics.mf;
    }
    return null;
  }
}
