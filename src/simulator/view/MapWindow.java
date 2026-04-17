package simulator.view;

import java.util.Map;
import javax.swing.SwingUtilities;
import simulator.view.MapViewer;

class MapWindow extends JFrame implements EcoSysObserver {

    private Controller ctrl;
    private AbstractMapViewer viewer;
    private Frame parent;

    MapWindow(Frame parent, Controller ctrl) {
        super("[MAP VIEWER]");
        this.ctrl = ctrl;
        this.parent = parent;
        intiGUI();
        // TODO Register the 'this' object as an observer.
        ctrl.addObserver(this);
    }

    private void intiGUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        // TODO Set contentPane to mainPanel.
        setContentPane(mainPanel);

        // TODO Create the viewer and add it to mainPanel (in the center).
        viewer = new MapViewer();
        mainPanel.add(viewer, BorderLayout.CENTER);

        // TODO In the windowClosing method, remove 'MapWindow.this' from the
        //      observers.
        addWindowListener(
            new WindowListener() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    ctrl.removeObserver(MapWindow.this);
                    dispose();
                }
            }
        );

        pack();
        if (this.parent != null) setLocation(
            //
            this.parent.getLocation().x +
                parent.getWidth() / 2 -
                getWidth() / 2, //
            this.parent.getLocation().y +
                parent.getHeight() / 2 -
                getHeight() / 2
        );
        setResizable(false);
        setVisible(true);
    }

    // TODO The rest of methods.
    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        SwingUtilities.invokeLater(() -> {
            viewer.reset(time, map, animals);
            pack();
        });
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        SwingUtilities.invokeLater(() -> {
            viewer.reset(time, map, animals);
            pack();
        });
    }

    @Override
    public void onAnimalAdded(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        AnimalInfo a
    ) {}

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {}

    @Override
    public void onAdvance(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        double dt
    ) {
        SwingUtilities.invokeLater(() -> {
            viewer.update(animals, time);
        });
    }
}
