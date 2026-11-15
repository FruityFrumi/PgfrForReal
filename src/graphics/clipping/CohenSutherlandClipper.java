package graphics.clipping;

import model.Line;
import model.Point;
import model.Polygon;

public final class CohenSutherlandClipper implements PolygonClipper {

    private static final int INSIDE = 0; // 0000
    private static final int LEFT = 1;   // 0001
    private static final int RIGHT = 2;  // 0010
    private static final int BOTTOM = 4; // 0100
    private static final int TOP = 8;    // 1000

    @Override
    public Polygon clip(Polygon subject, Polygon boundary) {
        if (boundary.getLines().isEmpty() || subject.getLines().isEmpty()) {
            return new Polygon();
        }

        // 1. Determine the rectangular clipping window from the boundary polygon's bounding box
        double xmin = Double.MAX_VALUE, ymin = Double.MAX_VALUE;
        double xmax = -Double.MAX_VALUE, ymax = -Double.MAX_VALUE;

        for (Line line : boundary.getLines()) {
            Point p = line.getPoint1();
            xmin = Math.min(xmin, p.getX());
            ymin = Math.min(ymin, p.getY());
            xmax = Math.max(xmax, p.getX());
            ymax = Math.max(ymax, p.getY());
        }

        Polygon result = new Polygon();

        // 2. Clip each line of the subject polygon using Cohen-Sutherland algorithm
        for (Line line : subject.getLines()) {
            Line clippedLine = clipLine(line, xmin, ymin, xmax, ymax);
            if (clippedLine != null) {
                result.addLine(clippedLine);
            }
        }

        return result;
    }

    private Line clipLine(Line line, double xmin, double ymin, double xmax, double ymax) {
        double x0 = line.getPoint1().getX();
        double y0 = line.getPoint1().getY();
        double x1 = line.getPoint2().getX();
        double y1 = line.getPoint2().getY();

        int outcode0 = computeOutCode(x0, y0, xmin, ymin, xmax, ymax);
        int outcode1 = computeOutCode(x1, y1, xmin, ymin, xmax, ymax);
        boolean accept = false;

        while (true) {
            if ((outcode0 | outcode1) == 0) {
                // Bitwise OR is 0: both points are inside the window
                accept = true;
                break;
            } else if ((outcode0 & outcode1) != 0) {
                // Bitwise AND is not 0: both points share an outside zone (completely outside)
                break;
            } else {
                // Some segment of the line lies within the clipping window
                double x = 0, y = 0;
                int outcodeOut = (outcode0 != 0) ? outcode0 : outcode1;

                if ((outcodeOut & TOP) != 0) {
                    x = x0 + (x1 - x0) * (ymax - y0) / (y1 - y0);
                    y = ymax;
                } else if ((outcodeOut & BOTTOM) != 0) {
                    x = x0 + (x1 - x0) * (ymin - y0) / (y1 - y0);
                    y = ymin;
                } else if ((outcodeOut & RIGHT) != 0) {
                    y = y0 + (y1 - y0) * (xmax - x0) / (x1 - x0);
                    x = xmax;
                } else if ((outcodeOut & LEFT) != 0) {
                    y = y0 + (y1 - y0) * (xmin - x0) / (x1 - x0);
                    x = xmin;
                }

                if (outcodeOut == outcode0) {
                    x0 = x;
                    y0 = y;
                    outcode0 = computeOutCode(x0, y0, xmin, ymin, xmax, ymax);
                } else {
                    x1 = x;
                    y1 = y;
                    outcode1 = computeOutCode(x1, y1, xmin, ymin, xmax, ymax);
                }
            }
        }

        if (accept) {
            return new Line(
                    new Point((int) Math.round(x0), (int) Math.round(y0)),
                    new Point((int) Math.round(x1), (int) Math.round(y1)),
                    line.getColor()
            );
        }
        return null;
    }

    private int computeOutCode(double x, double y, double xmin, double ymin, double xmax, double ymax) {
        int code = INSIDE;
        if (x < xmin) {
            code |= LEFT;
        } else if (x > xmax) {
            code |= RIGHT;
        }
        if (y < ymin) {
            code |= BOTTOM;
        } else if (y > ymax) {
            code |= TOP;
        }
        return code;
    }
}