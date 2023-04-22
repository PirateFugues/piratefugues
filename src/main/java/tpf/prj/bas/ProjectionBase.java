// code by jph
package tpf.prj.bas;

import tpf.prj.ScoreImages;

public interface ProjectionBase { // use to be non-public
  /** only called from db build
   * 
   * @param myScoreImages */
  void add(ScoreImages scoreImages);
}
