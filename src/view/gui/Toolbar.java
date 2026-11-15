package view.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import view.gui.icons.TrashIcon;

public final class Toolbar extends JPanel {

    private final Button seedFillButton;
    private final Button clipperHodgmanButton;
    private final Button clipperCohenButton;

    private static final Color DIVIDER = new Color(0x3A3E43);
    private static final Color BACKGROUND = new Color(0x25282C);

    public Toolbar() {
        super(new BorderLayout());
        setOpaque(true);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
            BorderFactory.createEmptyBorder(10, 6, 4, 6)
        ));

        JPanel fillControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        seedFillButton = new Button("Seed fill", false);
        fillControls.setOpaque(false);
        fillControls.add(seedFillButton);
        add(fillControls, BorderLayout.WEST);



        JPanel ClipperHodgman = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        clipperHodgmanButton = new Button("Clipper-Hodgman", false);
        ClipperHodgman.setOpaque(false);
        ClipperHodgman.add(clipperHodgmanButton);
        add(ClipperHodgman, BorderLayout.EAST);

        JPanel ClipperCohen = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        clipperCohenButton = new Button("Clipper-ft", false);
        ClipperCohen.setOpaque(false);
        ClipperCohen.add(clipperCohenButton);
        add(ClipperCohen, BorderLayout.CENTER);

    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferredSize = super.getPreferredSize();
        preferredSize.height = 56;
        return preferredSize;
    }

    public void setSeedFillMode(boolean active) {
        seedFillButton.setText(active ? "Vyberte bod" : "Seed fill");
    }

    public void addSeedFillListener(ActionListener listener) {
        seedFillButton.addActionListener(listener);
    }

    public void addSquareClipperListener(ActionListener listener) {clipperCohenButton.addActionListener(listener);}

    public void addClipperHodgmanListener(ActionListener listener) {clipperHodgmanButton.addActionListener(listener);}
}
