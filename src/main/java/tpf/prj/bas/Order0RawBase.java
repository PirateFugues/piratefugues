// code by jph
package tpf.prj.bas;

import tpf.prj.JointProjection;

/** in the entire MusedataBase there are 136657 different Order0Raw Joints.
 * 48285 of these 136657 violate the crossing projection, i.e. 35.333 %. */
class Order0RawBase extends JointBase {
  @Override
  JointProjection getJointProjection() {
    return (JointProjection) Condition.Order0Raw.getProjection();
  }
}
