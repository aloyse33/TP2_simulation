package simulator.view;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import simulator.control.Controller;
import simulator.model.*;

class StatusBar extends JPanel implements EcoSysObserver {

    // TODO Add necessary fields.
    private JLabel timeLab;
    private JLabel animalsLab;
    private JLabel dimLab;

    StatusBar(Controller ctrl) {
        initGUI();
        // TODO Register the 'this' object as an observer.
        ctrl.addObserver(this);
    }

    private void initGUI() {
        this.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setBorder(BorderFactory.createBevelBorder(1));

        // TODO Create several JLabels for the time, the number of animals, and the
        //      dimension and add them to the panel. You can use the following code
        //      to add a vertical separator:
        //
        //     JSeparator s = new JSeparator(JSeparator.VERTICAL);
        //     s.setPreferredSize(new Dimension(10, 20));
        //     this.add(s);

        timeLab = new JLabel("Time: 0.0");
        animalsLab = new JLabel("Total Animals: 0");
        dimLab = new JLabel("Dimention: 0x0 0x0");

        this.add(timeLab);
        JSeparator s1 = new JSeparator(JSeparator.VERTICAL);
        s1.setPreferredSize(new Dimension(10, 20));
        this.add(s1);

        this.add(animalsLab);
        JSeparator s2 = new JSeparator(JSeparator.VERTICAL);
        s2.setPreferredSize(new Dimension(10, 20));
        this.add(s2);

        this.add(dimLab);
    }

    // TODO The rest of methods.

    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        update(time, map, animals);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        update(time, map, animals);
    }

    @Override
    public void onAnimalAdded(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        AnimalInfo a
    ) {
        update(time, map, animals);
    }

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
        dimLab.setText(
            "Dimention: " +
                map.getWidth() +
                "x" +
                map.getHeight() +
                " " +
                map.getRows() +
                "x" +
                map.getCols()
        );
    }

    @Override
    public void onAdvance(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        double dt
    ) {
        update(time, map, animals);
    }

    private void update(double time, MapInfo map, List<AnimalInfo> animals) {
        if (time >= 0) {
            timeLab.setText("Time: " + time);
        }
        if (animals != null) {
            animalsLab.setText("Total Animals: " + animals.size());
        }
        dimLab.setText(
            "Dimention: " +
                map.getWidth() +
                "x" +
                map.getHeight() +
                " " +
                map.getRows() +
                "x" +
                map.getCols()
        );
    }
}
