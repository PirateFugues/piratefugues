// code by jph
package tpf.eng.sub;

import tpf.plg.edt.NoteEditor;

public interface EditorSubscriber {
  void noteEditorChanged(NoteEditor noteEditor);
}
