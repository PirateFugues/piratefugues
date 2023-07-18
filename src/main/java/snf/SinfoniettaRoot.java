package snf;

import java.io.File;

import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.tensor.ext.HomeDirectory;

public enum SinfoniettaRoot {
  INSTANCE;

  public final File userdocs = HomeDirectory.Documents(Sinfonietta.class.getSimpleName());
  public final ResourceLocator resourceLocator = new ResourceLocator(new File(userdocs, "properties"));
  public final ResourceLocator resource_windowBounds = resourceLocator.sub(WindowBounds.class.getSimpleName());

}
