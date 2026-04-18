package simulator.view;

import java.awt.BorderLayout;
import java.io.File;
import java.io.FileInputStream;
import javax.swing.*;
import org.json.JSONObject;
import org.json.JSONTokener;
import simulator.control.Controller;
import simulator.launcher.Main;

class ControlPanel extends JPanel {

    private Controller ctrl;
    private ChangeRegionsDialog changeRegionsDialog;

    private JToolBar toolaBar;
    private JFileChooser fc;
    private boolean stopped = true; // used for the buttons run/stop
    private JButton quitButton;

    // TODO add fields here
    private JButton openButton, viewerButton, regionsButton, runButton, stopButton;
    private JSpinner stepSpinner;
    private JTextField deltaTimeField;

    ControlPanel(Controller ctrl) {
        this.ctrl = ctrl;
        this.changeRegionsDialog = new ChangeRegionsDialog(ctrl);
        initGUI();
    }

    private void initGUI() {
        setLayout(new BorderLayout());
        toolaBar = new JToolBar();
        add(toolaBar, BorderLayout.PAGE_START);

        // TODO create the different widgets (buttons, etc.) and add them to toolaBar.
        //      All of them must have their corresponding tooltip. You can use
        //      this.toolaBar.addSeparator() to add the vertical separator line
        //      between the components that need it.

        //open button
        this.openButton = new JButton();
        this.openButton.setToolTipText("Open simulation from a file");
        this.openButton.setIcon(new ImageIcon("resources/icons/open.png"));
        this.openButton.addActionListener(e -> openFile());
        this.toolaBar.add(openButton);
        this.toolaBar.addSeparator();

        //viewer button
        this.viewerButton = new JButton();
        this.viewerButton.setToolTipText("Open simulation with a viewer");
        this.viewerButton.setIcon(new ImageIcon("resources/icons/viewer.png"));
        this.viewerButton.addActionListener(e -> openViewer());
        this.toolaBar.add(viewerButton);
        this.toolaBar.addSeparator();

        //regions button
        this.regionsButton = new JButton();
        this.regionsButton.setToolTipText("Modify regions");
        this.regionsButton.setIcon(
            new ImageIcon("resources/icons/regions.png")
        );
        this.regionsButton.addActionListener(e ->
            changeRegionsDialog.open(ViewUtils.getWindow(this))
        );
        this.toolaBar.add(regionsButton);
        this.toolaBar.addSeparator();

        //run button
        this.runButton = new JButton();
        this.runButton.setToolTipText("Run the simulation");
        this.runButton.setIcon(new ImageIcon("resources/icons/run.png"));
        this.runButton.addActionListener(e -> startSimulation());
        this.toolaBar.add(runButton);
        this.toolaBar.addSeparator();

        //stop button
        this.stopButton = new JButton();
        this.stopButton.setToolTipText("Stop the simulation");
        this.stopButton.setIcon(new ImageIcon("resources/icons/stop.png"));
        this.stopButton.addActionListener(e -> stoppedSim());
        this.toolaBar.add(stopButton);
        this.toolaBar.addSeparator();

        // Steps spinner
        this.stepSpinner = new JSpinner(
            new SpinnerNumberModel(10, 1, 10000, 1)
        );
        this.stepSpinner.setToolTipText("Number of steps");
        this.toolaBar.add(new JLabel(" Step: "));
        this.toolaBar.add(stepSpinner);
        this.toolaBar.addSeparator();

        //DeltaTime field
        this.deltaTimeField = new JTextField(Main.deltaTime.toString(), 5);
        this.deltaTimeField.setToolTipText("Delta time");
        this.toolaBar.add(new JLabel(" dt: "));
        this.toolaBar.add(deltaTimeField);
        this.toolaBar.addSeparator();

        // Quit Button
        this.toolaBar.add(Box.createGlue()); // this aligns the button to the right
        this.toolaBar.addSeparator();
        this.quitButton = new JButton();
        this.quitButton.setToolTipText("Quit");
        this.quitButton.setIcon(new ImageIcon("resources/icons/exit.png"));
        this.quitButton.addActionListener(e -> ViewUtils.quit(this));
        this.toolaBar.add(quitButton);

        // TODO Initialize this.fc with an instance of JFileChooser. To make it always
        //      open in the examples folder you can use:
        //
        //      this.fc.setCurrentDirectory(new File(System.getProperty("user.dir") + "/resources/examples"));
        this.fc = new JFileChooser();
        this.fc.setCurrentDirectory(
            new File(System.getProperty("user.dir") + "/resources/examples")
        );

        // TODO Initialize this.changeRegionsDialog with a corresponding instance.
    }

    // TODO The rest of methods.

    private void openFile() {
        int value = fc.showOpenDialog(ViewUtils.getWindow(this));
        if (value == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                FileInputStream input = new FileInputStream(file);
                JSONObject json = new JSONObject(new JSONTokener(input));
                int cols = json.getInt("cols");
                int rows = json.getInt("rows");
                int width = json.getInt("width");
                int height = json.getInt("height");
                ctrl.reset(cols, rows, width, height);
                ctrl.loadData(json);
            } catch (Exception e) {
                ViewUtils.showErrorMsg(
                    ViewUtils.getWindow(this),
                    e.getMessage()
                );
            }
        }
    }

    private void openViewer() {
        new MapWindow(null, ctrl);
    }

    private void startSimulation() {
        this.stopped = false;
        hideButton();
        int steps = (Integer) stepSpinner.getValue();
        double dt;
        try {
            dt = Double.parseDouble(deltaTimeField.getText());
        } catch (Exception e) {
            ViewUtils.showErrorMsg(
                ViewUtils.getWindow(this),
                "Invalide deltaTime"
            );
            dt = Main.deltaTime;
        }
        runSim(steps, dt);
    }

    private void stoppedSim() {
        this.stopped = true;
        showButton();
    }

    private void runSim(int n, double dt) {
        if (n > 0 && !this.stopped) {
            try {
                this.ctrl.advance(dt);
                SwingUtilities.invokeLater(() -> runSim(n - 1, dt));
            } catch (Exception e) {
                // TODO call ViewUtils.showErrorMsg with the appropriate
                //      error message
                ViewUtils.showErrorMsg(
                    ViewUtils.getWindow(this),
                    e.getMessage()
                );
                // TODO enable all buttons
                showButton();
                this.stopped = true;
            }
        } else {
            // TODO enable all buttons
            showButton();
            this.stopped = true;
        }
    }

    private void hideButton() {
        openButton.setEnabled(false);
        viewerButton.setEnabled(false);
        regionsButton.setEnabled(false);
        quitButton.setEnabled(false);
        runButton.setEnabled(false);
        stopButton.setEnabled(true);
    }

    private void showButton() {
        openButton.setEnabled(true);
        viewerButton.setEnabled(true);
        regionsButton.setEnabled(true);
        quitButton.setEnabled(true);
        runButton.setEnabled(true);
        stopButton.setEnabled(false);
    }
}
