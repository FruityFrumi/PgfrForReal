package controller;

import graphics.clipping.CohenSutherlandClipper;
import graphics.filler.ScanlineFiller;
import graphics.filler.RecursiveSeedFiller;
import graphics.filler.SeedFiller;
import graphics.clipping.PolygonClipper;
import graphics.clipping.SutherlandHodgmanClipper;
import graphics.rasterizer.PolygonOutlineRasterizer;
import graphics.rasterizer.PolygonRasterizer;
import graphics.rasterizer.XiaolinWuLineRasterizer;
import model.Line;
import model.Point;
import model.Polygon;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

import javax.swing.AbstractAction;

import static java.awt.event.KeyEvent.VK_C;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    private final Canvas canvas;
    private final Toolbar toolbar;

    private final PolygonClipper sutherlandHodgmanClipper;
    private final PolygonClipper cohenSutherlandClipper;
    private Polygon clippingPolygon;
    private Polygon squareForClipper;

    private Line previewLine;
    private final Polygon polygon;
    private final PolygonRasterizer polygonRasterizer;

    private boolean squareDrawingMode;
    private Point squareStartPoint;
    private Point squareCurrentPoint;

    private Point seedFillPoint;
    private boolean seedFillMode;
    private final SeedFiller seedFiller;
    private final ScanlineFiller scanlineFiller;


    // Active clipper method - fixed list of values:D
    private enum ClipperType {
        NONE,
        SUTHERLAND_HODGMAN,
        COHEN_SUTHERLAND
    }
    private ClipperType activeClipper = ClipperType.NONE;


    private static final int LINE_COLOR = Color.WHITE.getRGB();
    private static final int PREVIEW_COLOR = Color.RED.getRGB();
    private static final int ORIGINAL_COLOR = new Color(0x9099A3).getRGB();
    private static final int CLIPPED_COLOR = new Color(0xA4F2DF).getRGB();
    private static final int CLIPPING_POLYGON_COLOR = new Color(0xE6B85C).getRGB();
    private static final int FILL_COLOR = new Color(0x58BFA9).getRGB();

    private static final List<Point> CLIPPING_POLYGON_VERTICES = List.of(
            new Point(250, 100),
            new Point(450, 200),
            new Point(400, 450),
            new Point(100, 450),
            new Point(50, 250)
    );

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.polygon = new Polygon();
        this.sutherlandHodgmanClipper = new SutherlandHodgmanClipper();
        this.cohenSutherlandClipper = new CohenSutherlandClipper();
        this.scanlineFiller = new ScanlineFiller(canvas.getRaster());
        this.seedFiller = new RecursiveSeedFiller(canvas.getRaster());
        this.polygonRasterizer = new PolygonOutlineRasterizer(new XiaolinWuLineRasterizer(canvas.getRaster()));
        this.clippingPolygon = null;
        this.squareForClipper = null;
    }

    public void init() {

        toolbar.addSeedFillListener(_ -> toggleSeedFillMode());
        toolbar.addClipperHodgmanListener(_ -> toggleSutherlandHodgmanClipper());
        toolbar.addSquareClipperListener(_ -> toggleSquareDrawingMode());
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(VK_C, 0), "clearCanvas");
        canvas.getActionMap().put("clearCanvas", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                clearDrawing();
            }
        });

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (event.getButton() == MouseEvent.BUTTON1) {
                    if (seedFillMode) {
                        fillAt(event);
                    } else if (squareDrawingMode) {
                        squareStartPoint = getPoint(event);
                        squareCurrentPoint = squareStartPoint;
                        render();
                    } else {
                        startLine(event);
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1) {
                    return;
                }

                if (squareDrawingMode && squareStartPoint != null) {
                    Point endPoint = getPoint(event);
                    squareForClipper = createRectangle(squareStartPoint, endPoint, CLIPPING_POLYGON_COLOR);
                    squareStartPoint = null;
                    squareCurrentPoint = null;
                    squareDrawingMode = false; // Exit mode after drawing
                    activeClipper = ClipperType.COHEN_SUTHERLAND;
                    render();
                    return;
                }

                if (previewLine == null) {
                    return;
                }
                Point finalPoint = snapPoint(previewLine.getPoint1(), getPoint(event), event.isShiftDown());
                polygon.addLine(new Line(previewLine.getPoint1(), finalPoint, LINE_COLOR));
                previewLine = null;
                render();
            }
        });

        canvas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent event) {
                if (squareDrawingMode && squareStartPoint != null) {
                    squareCurrentPoint = getPoint(event);
                    render();
                } else if (previewLine != null) {
                    Point currentPoint = snapPoint(previewLine.getPoint1(), getPoint(event), event.isShiftDown());
                    previewLine = new Line(previewLine.getPoint1(), currentPoint, PREVIEW_COLOR);
                    render();
                }
            }
        });

        render();
    }

    private void render() {
        canvas.clear();
        Polygon subject = withPreviewLine(polygon, previewLine);
        Polygon clipped = null;


        if (activeClipper == ClipperType.SUTHERLAND_HODGMAN && clippingPolygon != null) {
            try {
                clipped = sutherlandHodgmanClipper.clip(subject, clippingPolygon);
            } catch (UnsupportedOperationException | IllegalArgumentException e) {
                clipped = null;
            }
            if (clipped != null) {
                scanlineFiller.fill(clipped, FILL_COLOR);
            }
        } else if (activeClipper == ClipperType.COHEN_SUTHERLAND && squareForClipper != null) {
            try {
                clipped = cohenSutherlandClipper.clip(subject, squareForClipper);
            } catch (UnsupportedOperationException | IllegalArgumentException e) {
                clipped = null;
            }
        } else {
            scanlineFiller.fill(subject, FILL_COLOR);
        }

        polygonRasterizer.rasterize(withColor(polygon, ORIGINAL_COLOR), previewLine);

        if (clipped != null) {
            polygonRasterizer.rasterize(withColor(clipped, CLIPPED_COLOR), null);
        }

        // Rasterize active clipping boundary
        if (activeClipper == ClipperType.SUTHERLAND_HODGMAN && clippingPolygon != null) {
            polygonRasterizer.rasterize(clippingPolygon, null);
        } else if (activeClipper == ClipperType.COHEN_SUTHERLAND && squareForClipper != null) {
            polygonRasterizer.rasterize(squareForClipper, null);
        }

        // Rasterize preview square while dragging
        if (squareStartPoint != null && squareCurrentPoint != null) {
            Polygon previewSquare = createRectangle(squareStartPoint, squareCurrentPoint, CLIPPING_POLYGON_COLOR);
            polygonRasterizer.rasterize(previewSquare, null);
        }

        if (seedFillPoint != null) {
            seedFiller.fill(seedFillPoint.getX(), seedFillPoint.getY(), canvas.getBackgroundColor(), FILL_COLOR);
        }
        canvas.repaint();
    }

    private void clearDrawing() {
        polygon.clear();
        previewLine = null;
        seedFillPoint = null;
        seedFillMode = false;
        squareDrawingMode = false;
        squareStartPoint = null;
        squareCurrentPoint = null;
        clippingPolygon = null;
        squareForClipper = null;
        activeClipper = ClipperType.NONE;
        toolbar.setSeedFillMode(false);
        render();
    }

    private void toggleSeedFillMode() {
        seedFillMode = !seedFillMode;
        toolbar.setSeedFillMode(seedFillMode);
        render();
    }

    private void fillAt(MouseEvent event) {
        Point seed = getPoint(event);
        Integer seedColor = canvas.getRaster().getPixel(seed.getX(), seed.getY());
        if (seedFillPoint != null && seedColor != null && seedColor == FILL_COLOR) {
            seedFillPoint = null;
            render();
            return;
        }

        boolean filled = seedFiller.fill(seed.getX(), seed.getY(), canvas.getBackgroundColor(), FILL_COLOR);
        if (filled) {
            seedFillPoint = seed;
            render();
        }
    }

    private Point getPoint(MouseEvent event) {
        return new Point(event.getX(), event.getY());
    }

    private void startLine(MouseEvent event) {
        seedFillPoint = null;
        Point startPoint = polygon.getLastPoint();
        if (startPoint == null) {
            startPoint = getPoint(event);
        }
        previewLine = new Line(startPoint, startPoint, PREVIEW_COLOR);
        render();
    }

    private Polygon withColor(Polygon source, int color) {
        Polygon result = new Polygon();
        for (Line line : source.getLines()) {
            result.addLine(new Line(line.getPoint1(), line.getPoint2(), color));
        }
        return result;
    }

    private Polygon withPreviewLine(Polygon source, Line preview) {
        Polygon result = new Polygon();
        for (Line line : source.getLines()) {
            result.addLine(line);
        }
        if (preview != null) {
            result.addLine(preview);
        }
        return result;
    }

    private Polygon createPolygon(List<? extends Point> vertices, int color) {
        Polygon result = new Polygon();
        for (int i = 0; i + 1 < vertices.size(); i++) {
            result.addLine(new Line(vertices.get(i), vertices.get(i + 1), color));
        }
        return result;
    }

    private Point snapPoint(Point start, Point current, boolean shiftDown) {
        if (!shiftDown) {
            return current;
        }
        int dx = current.getX() - start.getX();
        int dy = current.getY() - start.getY();
        if (dx == 0 && dy == 0) {
            return current;
        }
        double angle = Math.atan2(dy, dx);
        double snappedAngle = Math.round(angle / (Math.PI / 4)) * (Math.PI / 4);
        double distance = Math.hypot(dx, dy);
        int snappedX = (int) Math.round(start.getX() + distance * Math.cos(snappedAngle));
        int snappedY = (int) Math.round(start.getY() + distance * Math.sin(snappedAngle));
        return new Point(snappedX, snappedY);
    }

    private void toggleSutherlandHodgmanClipper() {
        squareDrawingMode = false;
        squareStartPoint = null;
        squareCurrentPoint = null;

        // Ensure mutual exclusivity and proper toggling
        if (activeClipper == ClipperType.SUTHERLAND_HODGMAN) {
            activeClipper = ClipperType.NONE;
            clippingPolygon = null;
        } else {
            activeClipper = ClipperType.SUTHERLAND_HODGMAN;
            clippingPolygon = createPolygon(CLIPPING_POLYGON_VERTICES, CLIPPING_POLYGON_COLOR);
            squareForClipper = null;
        }
        render();
    }

    private void toggleSquareDrawingMode() {
        squareDrawingMode = !squareDrawingMode;
        seedFillMode = false;
        clippingPolygon = null;
        if (squareDrawingMode) {
            activeClipper = ClipperType.NONE; // Will become COHEN_SUTHERLAND once drawn
        }
        render();
    }

    private Polygon createRectangle(Point p1, Point p2, int color) {
        int xMin = Math.min(p1.getX(), p2.getX());
        int yMin = Math.min(p1.getY(), p2.getY());
        int xMax = Math.max(p1.getX(), p2.getX());
        int yMax = Math.max(p1.getY(), p2.getY());

        // Always define vertices in a strict, consistent clockwise order:
        // Top-Left -> Top-Right -> Bottom-Right -> Bottom-Left
        List<Point> vertices = List.of(
                new Point(xMin, yMin),
                new Point(xMax, yMin),
                new Point(xMax, yMax),
                new Point(xMin, yMax)
        );
        return createPolygon(vertices, color);
    }
}
