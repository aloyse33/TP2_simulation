package simulator.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.*;

class SpeciesTableModel extends AbstractTableModel implements EcoSysObserver {

    // TODO Declare necessary fields.
    private List<String> species;
    private Map<String, int[]> data;
    private Animal.State[] states;

    SpeciesTableModel(Controller ctrl) {
        // TODO Initialize corresponding data structures.
        this.species = new ArrayList<>();
        this.data = new HashMap<>();
        this.states = Animal.State.values();
        // TODO Register the 'this' object as an observer.
        ctrl.addObserver(this);
    }

    // TODO The rest of methods.

    @Override
    public int getRowCount() {
        return species.size();
    }

    @Override
    public int getColumnCount() {
        return states.length + 1;
    }

    @Override
    public String getColumnName(int col) {
        if (col == 0) return "Species";
        return states[col - 1].toString();
    }

    @Override
    public Object getValueAt(int row, int col) {
        String sp = species.get(row);
        if (col == 0) return sp;
        return data.get(sp)[col - 1];
    }

    private void update(List<AnimalInfo> animalsInfo) {
        data.clear();
        species.clear();

        if (animalsInfo == null) {
            fireTableDataChanged();
            return;
        }

        for (AnimalInfo a : animalsInfo) {
            String g = a.getGeneticCode();
            if (!data.containsKey(g)) {
                data.put(g, new int[states.length]);
                species.add(g);
            }
            int index = a.getState().ordinal();
            data.get(g)[index]++;
        }
        fireTableDataChanged();
    }

    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        update(animals);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        update(animals);
    }

    @Override
    public void onAnimalAdded(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        AnimalInfo a
    ) {
        update(animals);
    }

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
        //Nothing
    }

    @Override
    public void onAdvance(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        double dt
    ) {
        update(animals);
    }
}
