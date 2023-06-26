// code by jph
package tpf.enc.adv;

import eng.xml.XmlNote;

interface LilypondMap {
  /** function is required to write a LilyPond element of the same duration as myXmlNote
   * 
   * @param ticks position in score
   * @param myXmlNote
   * @throws Exception when writing to OutputStream fails */
  void intercept(int ticks, XmlNote myXmlNote);
}
