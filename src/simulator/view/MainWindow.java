package simulator.view;

import java.awt.*;
import javax.swing.*;

import simulator.control.Controller;
import simulator.view.InfoTable;

public class MainWindow extends JFrame {

    private Controller ctrl;

    public MainWindow(Controller ctrl) {
        super("[ECOSYSTEM SIMULATOR]");
        this.ctrl = ctrl;
        initGUI();
    }

    private void initGUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        // TODO create a ControlPanel and add it to PAGE_START of mainPanel
        ControlPanel controlPanel = new ControlPanel(ctrl);
        mainPanel.add(controlPanel, BorderLayout.PAGE_START);

        // TODO create a StatusBar and add it to PAGE_END of mainPanel
        StatusBar statusBar = new StatusBar(ctrl);
        mainPanel.add(statusBar, BorderLayout.LINE_END);

        // A pabel for the tables (it uses vertical BoxLayout)
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // TODO create the species table and add it to contentPanel.
        //      Use setPreferredSize(new Dimension(500, 250)) to set the size.
        InfoTable speciesTable = new InfoTable(
            "Species",
            new SpeciesTableModel(ctrl)
        );
        speciesTable.setPreferredSize(new Dimension(500, 250));
        contentPanel.add(speciesTable);

        // TODO Create the regions table and add it to contentPanel.
        //      Usa setPreferredSize(new Dimension(500, 250)) to set the size.
        InfoTable regionTable = new InfoTable(
            "Regions",
            new RegionsTableModel(ctrl)
        );
        regionTable.setPreferredSize(new Dimension(500, 250));
        contentPanel.add(regionTable);
        // TODO call ViewUtils.quit(MainWindow.this) in the windowClosing method.
        addWindowListener(
            new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    ViewUtils.quit(MainWindow.this);
                }
            }
        );

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setVisible(true);
    }
}
