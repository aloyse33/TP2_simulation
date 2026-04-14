package simulator.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;
import simulator.model.AnimalInfo;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

class RegionsTableModel extends AbstractTableModel implements EcoSysObserver {

    // TODO Declare necessary fields.
    private List<MapInfo.RegionData> data;
    private Diet[] diets;

    RegionsTableModel(Controller ctrl) {
        // TODO Initialize corresponding data structures.
        this.data = new ArrayList<>();
        this.diets = Diet.values();
        // TODO Register the 'this' object as an observer.
        ctrl.addObserver(this);
    }

    // TODO The rest of methods.

    @Override
    public int getColumnCount() {
        return 3 + diets.length;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public String getColumnName(int col) {
        if (col == 0) return "Row";
        if (col == 1) return "Col";
        if (col == 2) return "Desc.";
        return diets[col - 3].toString();
    }

    @Override
    public Object getValueAt(int row, int col) {
        MapInfo.RegionData rd = data.get(row);
        RegionInfo r = rd.r();

        if (col == 0) return rd.row();
        if (col == 1) return rd.col();
        if (col == 2) return r.toString();

        Diet d = diets[col - 3];
        return contByDiet(r, d);
    }

    private long contByDiet(RegionInfo r, Diet d) {
        return r
            .getAnimalsInfo()
            .stream()
            .filter(a -> a.getDiet() == d)
            .count();
    }

    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        update(map);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        update(map);
    }

    @Override
    public void onAnimalAdded(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        AnimalInfo a
    ) {
        update(map);
    }

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
        update(map);
    }

    @Override
    public void onAdvance(
        double time,
        MapInfo map,
        List<AnimalInfo> animals,
        double dt
    ) {
        update(map);
    }

    private void update(MapInfo map) {
        data.clear();
        for (MapInfo.RegionData rd : map) {
            data.add(rd);
        }
        fireTableDataChanged();
    }
}
