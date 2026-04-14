package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.json.JSONArray;
import org.json.JSONObject;
import simulator.model.MapInfo;

public class RegionManager implements AnimalMapView {

    private final int width;
    private final int height;
    private final int cols;
    private final int rows;

    private final int regionWidth;
    private final int regionHeight;

    private Region[][] region;

    private Map<Animal, Region> animalRegion;

    //Constructor
    public RegionManager(int cols, int rows, int width, int height) {
        this.width = width;
        this.height = height;
        this.cols = cols;
        this.rows = rows;

        if (height == 0 || width == 0) {
            throw new IllegalArgumentException(
                "Height or width cannot be zero"
            );
        }

        this.regionWidth = width / cols;
        this.regionHeight = height / rows;

        this.region = new Region[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                region[i][j] = new DefaultRegion();
            }
        }

        this.animalRegion = new HashMap<>();
    }

    @Override
    public int getCols() {
        return cols;
    }

    @Override
    public int getRows() {
        return rows;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public int getRegionWidth() {
        return regionWidth;
    }

    @Override
    public int getRegionHeight() {
        return regionHeight;
    }

    @Override
    public List<Animal> getAnimalsInRange(Animal a, Predicate<Animal> filter) {
        List<Animal> animalsInView = new ArrayList<>();

        if (regionHeight == 0 || regionWidth == 0) {
            throw new IllegalArgumentException(
                "Height or width cannot be zero"
            );
        }

        int minRow = Math.max(
            0,
            (int) ((a.getPosition().getY() - a.getSightRange()) / regionHeight)
        );
        int maxRow = Math.min(
            rows - 1,
            ((int) (a.getPosition().getY() + a.getSightRange()) / regionHeight)
        );
        int minCol = Math.max(
            0,
            (int) ((a.getPosition().getX() - a.getSightRange()) / regionWidth)
        );
        int maxCol = Math.min(
            cols - 1,
            (int) ((a.getPosition().getX() + a.getSightRange()) / regionWidth)
        );

        for (int i = minRow; i <= maxRow; i++) {
            for (int j = minCol; j <= maxCol; j++) {
                Region r = region[i][j];
                for (Animal animalInr : r.getAnimals()) {
                    if (animalInr != a && filter.test(animalInr)) {
                        animalsInView.add(animalInr);
                    }
                }
            }
        }
        return Collections.unmodifiableList(animalsInView);
    }

    public void setRegion(int row, int col, Region r) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IllegalArgumentException("Invalid row or column");
        }
        Region oldRegion = region[row][col];

        for (Animal animal : oldRegion.getAnimals()) {
            r.addAnimal(animal);
            animalRegion.put(animal, r);
        }
        region[row][col] = r;
    }

    public void registerAnimal(Animal a) {
        a.init(this);
        int col = Math.min(
            Math.max((int) (a.getPosition().getX() / regionWidth), 0),
            cols - 1
        );
        int row = Math.min(
            Math.max((int) (a.getPosition().getY() / regionHeight), 0),
            rows - 1
        );

        Region r = region[row][col];
        r.addAnimal(a);
        animalRegion.put(a, r);
    }

    public void unregisterAnimal(Animal a) {
        Region r = animalRegion.get(a);
        if (r == null) {
            throw new IllegalArgumentException("Animal is not registered");
        }
        r.removeAnimal(a);
        animalRegion.remove(a);
    }

    public void updateAnimalRegion(Animal a) {
        int col = Math.min(
            Math.max((int) (a.getPosition().getX() / regionWidth), 0),
            cols - 1
        );
        int row = Math.min(
            Math.max((int) (a.getPosition().getY() / regionHeight), 0),
            rows - 1
        );

        Region newRegion = region[row][col];
        Region oldRegion = animalRegion.get(a);

        if (newRegion != oldRegion) {
            oldRegion.removeAnimal(a);
            newRegion.addAnimal(a);
            animalRegion.put(a, newRegion);
        }
    }

    @Override
    public double getFood(AnimalInfo a, double dt) {
        Region r = animalRegion.get(a);
        if (r == null) {
            throw new IllegalArgumentException("region is null in getfood()");
        }
        return r.getFood(a, dt);
    }

    public void updateAllRegions(double dt) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                region[i][j].update(dt);
            }
        }
    }

    @Override
    public JSONObject asJSON() {
        JSONObject js = new JSONObject();

        //we put the regions into the json file
        JSONArray r_arry = new JSONArray();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JSONObject jregion = new JSONObject();
                jregion.put("row", i);
                jregion.put("col", j);
                jregion.put("data", region[i][j].asJSON());
                r_arry.put(jregion);
            }
        }
        js.put("regions", r_arry);
        return js;
    }

    @Override
    public Iterator<MapInfo.RegionData> iterator() {
        return new Iterator<MapInfo.RegionData>() {
            private int currentRow = 0;
            private int currentCol = 0;

            @Override
            public boolean hasNext() {
                return currentRow < rows;
            }

            @Override
            public MapInfo.RegionData next() {
                Region currentRegion = region[currentRow][currentCol];
                MapInfo.RegionData data = new MapInfo.RegionData(
                    currentRow,
                    currentCol,
                    currentRegion
                );
                currentCol++;
                if (currentCol >= cols) {
                    currentCol = 0;
                    currentRow++;
                }
                return data;
            }
        };
    }
}
