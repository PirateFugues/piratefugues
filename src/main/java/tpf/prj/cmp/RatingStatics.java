// code by jph
package tpf.prj.cmp;

class RatingStatics {
  // static final List<List<OutputStream>> fileList = new ArrayList<>();
  // static {
  // DateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH'h'mm'm'ss"); // .SSSZ
  // TimeZone myTimeZone = TimeZone.getTimeZone("GMT");
  // myDateFormat.setTimeZone(myTimeZone);
  // File myRoot = new File("put/log INVALID", myDateFormat.format(new Date()));
  // myRoot.mkdirs();
  // // ---
  // for (Rating myR1 : Rating.values()) {
  // List<OutputStream> myList = new ArrayList<>();
  // for (Rating myR2 : Rating.values())
  // if (myR2.ordinal() < myR1.ordinal()) {
  // // SortedSet<String> mySortedSet = new TreeSet<String>();
  // // mySortedSet.add(myR1.toString().toLowerCase());
  // // mySortedSet.add(myR2.toString().toLowerCase());
  // // File myFile = new File(myRoot, String.format("%d.%d.%s.%s.txt",mySortedSet.first(),mySortedSet.last()));
  // File myFile = new File(myRoot, String.format("%02d.%02d_%s.%s.txt", myR1.ordinal(), myR2.ordinal(), myR1.toString(), myR2.toString()));
  // try {
  // OutputStream myOutputStream = new FileOutputStream(myFile);
  // myList.add(myOutputStream);
  // } catch (Exception myException) {
  // myException.printStackTrace();
  // }
  // }
  // fileList.add(myList);
  // }
  // Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
  // @Override
  // public void run() {
  // for (List<OutputStream> myList : fileList)
  // for (OutputStream myOutputStream : myList)
  // try {
  // myOutputStream.close();
  // } catch (Exception myException) {
  // myException.printStackTrace();
  // }
  // }
  // }));
  // }
  //
  // static synchronized void log(Tower myTower, List<List<Double>> myTriangle) {
  // try {
  // int division = myTower.myStackBuilder.myScoreModel.myScore.myDivision.at(myTower.ticks_offset);
  // int c0 = 0;
  // for (List<OutputStream> myList : fileList) {
  // int c1 = 0;
  // for (OutputStream myOutputStream : myList) {
  // myOutputStream.write(String.format("%d %d %.4f\n", division, myTower.myFinalList.size(), myTriangle.get(c0).get(c1)).getBytes());
  // ++c1;
  // }
  // ++c0;
  // }
  // } catch (Exception myException) {
  // myException.printStackTrace();
  // }
  // }
}
