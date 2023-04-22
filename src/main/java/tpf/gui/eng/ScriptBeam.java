// code by jph
package tpf.gui.eng;

// ??? class is incomplete and preliminary
class ScriptBeam {
  // static final double[] fac = { 1.23747, -0.313728, -0.165968, -0.959803 };
  // final int stem_height;
  // final int stem_offset = 0;
  //
  // // ---
  // ScriptBeam(StaffRow myStaffRow, Stem myStem, int depth, int height) {
  // super(myStaffRow, myStem, depth);
  // stem_height = height * pitch_unit;
  // }
  //
  // @Override
  // protected Shape paintHead(Graphics2D myGraphics, Point myPoint, Note myNote) {
  // myGraphics.drawString(myNote.myTone.getAccidentalUnicode(), myPoint.x, myPoint.y - 30);
  // Path2D myPath2D = new Path2D.Double();
  // if (myNote.ticks < quarter * 2) {
  // myPath2D.moveTo(1, 0);
  // final double dt = 0.15 * Math.max(6 - pitch_unit, 1); // unit is typically in the range of 2...6
  // final double f = 0.3;
  // for (double t = dt; t < NoteRendering.pi2; t += dt) {
  // double ct = Math.cos(t);
  // double st = Math.sin(t);
  // double rad = 0.9 + 0.1 * SimplexNoise.at(myPoint.x + myNote.ticks, myPoint.y, f * ct, f * st);
  // myPath2D.lineTo(rad * ct, rad * st);
  // }
  // myPath2D.closePath();
  // myPath2D.transform(new AffineTransform(fac));
  // } else {
  // myPath2D.moveTo(1, 0);
  // final double dt = 0.15 * Math.max(6 - pitch_unit, 1); // unit is typically in the range of 2...6
  // final double f = 0.5;
  // final double radians = NoteRendering.pi2 + 0.5 * SimplexNoise.at(myPoint.x, myPoint.y, myNote.ticks);
  // for (double t = dt; t < radians; t += dt) {
  // double ct = Math.cos(t);
  // double st = Math.sin(t);
  // double rad = 1.1 + 0.3 * SimplexNoise.at(myPoint.x + myNote.ticks, myPoint.y, f * ct, f * st);
  // myPath2D.lineTo(rad * ct, rad * st);
  // }
  // for (double t = radians; 0 < t; t -= dt) {
  // double ct = Math.cos(t);
  // double st = Math.sin(t);
  // double rad = 0.6 + 0.2 * SimplexNoise.at(myPoint.x, myPoint.y, f * ct, myNote.ticks + f * st);
  // myPath2D.lineTo(rad * ct, rad * st);
  // }
  // myPath2D.closePath();
  // myPath2D.transform(new AffineTransform(fac));
  // }
  // myPath2D.transform(new AffineTransform(pitch_unit, 0, 0, pitch_unit, myPoint.x, myPoint.y));
  // myGraphics.fill(myPath2D);
  // return myPath2D;
  // }
  //
  // @Override
  // protected void drawFlagBeamStem(Graphics2D myGraphics, int ticks, List<Note> myList) {
  // // if (1 == myList.size()) // draw stem and flags
  // int min = 100;
  // int max = -100;
  // for (Note myNote : myList) {
  // min = Math.min(min, myNote.myTone.myIvory.ivory);
  // max = Math.max(max, myNote.myTone.myIvory.ivory);
  // }
  // for (Note myNote : myList) {
  // drawFlagStem(myGraphics, ticks, myNote, myStem.equals(Stem.UP) ? max : min);
  // ticks += myNote.ticks;
  // }
  // // else
  // // drawBeamStem(myGraphics, ticks, myList);
  // // if (1 == myList.size()) // draw stem and flags
  // // drawFlagStem(myGraphics, ticks, myList.get(0));
  // // else
  // // drawBeamStem(myGraphics, ticks, myList);
  // //
  // // for (Note myNote : myList) {
  // // Path2D myPath2D = new Path2D.Double();
  // // }
  // }
  //
  // protected final void drawFlagStem(Graphics2D myGraphics, int ticks, Note myNote, int extreme) {
  // int pitch_zero = myRenderAttributes.ivory_zero;
  // int pitch_unit = myRenderAttributes.ivory_unit;
  // Stem myStem = myRenderAttributes.myStem;
  // // ---
  // int extreme_y = pitch_zero - extreme * pitch_unit;
  // Point myPoint = getNoteCenter(ticks, myNote);
  // myPoint.x += myStem.signature * pitch_unit; // (myStem.equals(Stem.UP) ? 1 : 0)
  // extreme_y = myPoint.y; // this does not make sense
  // final Point2D myPointTip = new Point2D.Double(myPoint.x, extreme_y - stem_height * myStem.signature
  // * (1 + SimplexNoise.at(myNote.ticks, myPoint.x * 0.35, myPoint.y + extreme * .7) * 0.1));
  // myGraphics.setPaint(new GradientPaint(myPoint, paint_color[0], myPointTip, paint_color[1]));
  // double wid = myStem.signature * pitch_unit * (0.5 + SimplexNoise.at(myPoint.y * 0.01, myPoint.x * 0.01) * 0.2);
  // if (myNote.ticks < whole) {// note has stem unless whole or longer
  // Path2D myPath2D = new Path2D.Double();
  // double dx = pitch_unit * myStem.signature * (0.9 + SimplexNoise.at(myPoint.x, myPoint.y, myNote.ticks) * 0.3);
  // myPath2D.moveTo(myPoint.x, myPoint.y);
  // myPath2D.curveTo( //
  // myPoint.x + dx, (2 * myPoint.y + myPointTip.getY()) / 3, //
  // myPoint.x + dx, (myPoint.y + 2 * myPointTip.getY()) / 3, //
  // myPointTip.getX(), myPointTip.getY());
  // myPath2D.lineTo(myPointTip.getX() - wid, myPointTip.getY());
  // myPath2D.curveTo( //
  // myPoint.x + dx - wid, (myPoint.y + 2 * myPointTip.getY()) / 3, //
  // myPoint.x + dx - wid, (2 * myPoint.y + myPointTip.getY()) / 3, //
  // myPoint.x - wid, myPoint.y);
  // // myPath2D.lineTo(myPoint.x, myPoint.y);
  // // myPath2D.curveTo(myPoint.x+dx,(2*myPoint.y + myPointTip.y) / 3,myPoint.x+dx,(myPoint.y + 2*myPointTip.y) / 3,myPointTip.x, myPointTip.y);
  // myPath2D.closePath();
  // // myGraphics.fillRect(myPoint.x, Math.min(myPointTip.y, myPoint.y - stem_offset) + 1, line_width, Math.abs(myPoint.y - stem_offset - myPointTip.y));
  // myGraphics.fill(myPath2D);
  // }
  // // ---
  // int flags = getFlags(myNote.ticks);
  // Stroke myStroke = myGraphics.getStroke();
  // myGraphics.setStroke(new BasicStroke((int) (pitch_unit * 0.7), BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER));
  // double dy = myStem.signature * pitch_unit * 1.3;
  // double piy = myPointTip.getY() + dy * 0.6;
  // int shift = myStem.equals(Stem.UP) ? -ticks_unit / 2 + 2 : -2;
  // for (@SuppressWarnings("unused")
  // int __ : new IntRange(flags)) {
  // myGraphics.drawLine((int) myPointTip.getX() + shift, (int) piy, //
  // (int) myPointTip.getX() + shift + ticks_unit / 2, (int) piy + myStem.signature * pitch_unit * 2 / 3);
  // piy += dy;
  // }
  // myGraphics.setStroke(myStroke);
  // }
  //
  // @Override
  // protected void drawDuration(Graphics2D myGraphics, int ticks, List<Note> myList) {
  // }
}
