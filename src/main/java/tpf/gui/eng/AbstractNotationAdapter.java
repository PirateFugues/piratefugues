//// code by jph
//package tpf.gui.eng;
//
//import javax.xml.bind.annotation.adapters.XmlAdapter;
//
//import tpf.gui.DesignTheme;
//
///** used to store {@link DesignTheme} */
//public class AbstractNotationAdapter extends XmlAdapter<String, AbstractNotation> {
//  @Override
//  public String marshal(AbstractNotation abstractNotation) throws Exception {
//    return abstractNotation.toString();
//  }
//
//  @Override
//  public AbstractNotation unmarshal(String string) throws Exception {
//    return AbstractNotation.valueOf(string);
//  }
//}
