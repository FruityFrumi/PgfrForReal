package controller;

import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import transforms.*;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {



    private final Cone cone;
    private final Pyramid pyramid;
    private final Ball ball;

    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;
    private final Solid bezier;
    private final Solid ferguson;
    private final Solid coon;

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        this.meshRenderer = new WireframeMeshRenderer(
            new GraphicsLineRasterizer(canvas.getRaster()),
            canvas.getRaster().getWidth(),
            canvas.getRaster().getHeight()
        );


        this.bezier = Curve.bezier();
        this.ferguson = Curve.ferguson();
        this.coon = Curve.coons();

        this.ball = new Ball();
        this.pyramid = new Pyramid();
        this.cone = new Cone();



        toolbar.registerShapeOption("pyramida");
        toolbar.getShapeOptions().get("pyramida").setSelected(true);

        toolbar.registerShapeOption("kužel");
        toolbar.getShapeOptions().get("kužel").setSelected(true);

        toolbar.registerShapeOption("koule");
        toolbar.getShapeOptions().get("koule").setSelected(true);

        toolbar.registerShapeOption("ferguson");
        toolbar.getShapeOptions().get("ferguson").setSelected(false);

        toolbar.registerShapeOption("bezier");
        toolbar.getShapeOptions().get("bezier").setSelected(false);

        toolbar.registerShapeOption("Conns");
        toolbar.getShapeOptions().get("Conns").setSelected(false);



        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);


    }

    public void init() {
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> render());

        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());

        toolbar.getShapeOptions().get("Conns").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("bezier").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("ferguson").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("koule").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("kužel").addActionListener(_ -> render());
        toolbar.getShapeOptions().get("pyramida").addActionListener(_ -> render());
    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
            toolbar.getShapesButton(), 0,
            toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {}

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private void registerResetShortcut() {
        // A window-level binding lets R reset the scene even when the canvas does not have focus.
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();



        if (toolbar.getShapeOptions().get("Conns").isSelected()) {
            meshRenderer.renderTransformed(coon, camera, projection, Color.red.getRGB());
        }
        if (toolbar.getShapeOptions().get("ferguson").isSelected()) {
            meshRenderer.renderTransformed(ferguson, camera, projection, Color.orange.getRGB());
        }
        if (toolbar.getShapeOptions().get("bezier").isSelected()) {
            meshRenderer.renderTransformed(bezier, camera, projection, Color.white.getRGB());
        }


        if (toolbar.getShapeOptions().get("koule").isSelected()) {
            Mat4 ballModel = new Mat4RotX(Math.toRadians(45.0)).mul(new Mat4Transl(0.2, 0.5, 0.0));
            meshRenderer.renderTransformed(ball, ballModel, camera, projection, Color.CYAN.getRGB());
        }

        if (toolbar.getShapeOptions().get("pyramida").isSelected()) {
            Mat4 pyramidModel = new Mat4RotY(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, 1.0, 0.0));
            meshRenderer.renderTransformed(pyramid, pyramidModel, camera, projection, Color.YELLOW.getRGB());
        }

        if (toolbar.getShapeOptions().get("kužel").isSelected()) {
            Mat4 coneModel = new Mat4Scale(0.5).mul(new Mat4Transl(-0.5, 0.85, -0.3));
            meshRenderer.renderTransformed(cone, coneModel, camera, projection, Color.pink.getRGB());
        }



        // Draw the X, Y, and Z axes only when selected; apply view and projection, but no object model transform.
        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
        }
        canvas.repaint();
    }

    private void resetScene() {


        toolbar.getAxesCheckBox().setSelected(false);

        toolbar.getShapeOptions().get("koule").setSelected(true);
        toolbar.getShapeOptions().get("kužel").setSelected(true);
        toolbar.getShapeOptions().get("pyramida").setSelected(true);

        toolbar.getShapeOptions().get("bezier").setSelected(false);
        toolbar.getShapeOptions().get("Conns").setSelected(false);
        toolbar.getShapeOptions().get("ferguson").setSelected(false);

        cameraController.reset();
        render();
    }

}
