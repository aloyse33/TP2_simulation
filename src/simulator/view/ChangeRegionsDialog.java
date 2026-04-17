package simulator.view;

import org.json.JSONObject;
import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.launcher.Main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

class ChangeRegionsDialog extends JDialog implements EcoSysObserver {

    private DefaultComboBoxModel<String> regionsModel;
    private DefaultComboBoxModel<String> fromRowModel;
    private DefaultComboBoxModel<String> toRowModel;
    private DefaultComboBoxModel<String> fromColModel;
    private DefaultComboBoxModel<String> toColModel;

    private JComboBox<String> fromRow;
    private JComboBox<String> toRow;
    private JComboBox<String> fromCol;
    private JComboBox<String> toCol;

    private DefaultTableModel dataTableModel;
    private Controller ctrl;
    private List<JSONObject> regionsInfo;

    private String[] headers = { "Key", "Value", "Description" };


    // TODO if necessary, add the attributes here.
    ChangeRegionsDialog(Controller ctrl) {
        super((Frame)null, true);
        this.ctrl = ctrl;
        initGUI();
        // TODO Register the 'this' object as an observer.
        ctrl.addObserver(this);
    }

    private void initGUI() {
        setTitle("Change Regions");
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        setContentPane(mainPanel);

        // TODO create several panels to organize the visual components in the
        //      dialog, and add them to mainpanel. E.g., one for the help text,
        //      one for the table, one for the comboboxes, and one for the buttons.
        JPanel helpPanel = new JPanel();
        mainPanel.add(helpPanel);

        JPanel tablePanel = new JPanel(new BorderLayout());
        mainPanel.add(tablePanel);

        JPanel comboPanel = new JPanel();
        mainPanel.add(comboPanel);

        JPanel buttonPanel = new JPanel();
        mainPanel.add(buttonPanel);


        // TODO create the help text that appears at the top of the dialog and
        //      add it to the corresponding dialog panel (See the Figures section).
        JLabel help = new JLabel("Select region type, the rows/cols interval, and provide values for the parameters in theValue column (default values are used for parameters with no value).");
        helpPanel.add(help);
        // this.regionsInfo will be used to set the information in the table.
        this.regionsInfo = Main.regionFactory.getInfo();

        // this.dataTableModel is a table model that includes all the parameters of
        // the region.
        this.dataTableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                // TODO Make only column 1 editable.
                if(column == 1) {
                    return true;
                } else {
                    return false;
                }
            }
        };
        this.dataTableModel.setColumnIdentifiers(this.headers);

        // TODO Create a JTable that uses dataTableModel, and add it to the dialog.
        JTable table = new JTable(dataTableModel);
        JScrollPane scroll = new JScrollPane(table);
        tablePanel.add(scroll);

        // this.regionsModel is a combobox model that includes the region types.
        this.regionsModel = new DefaultComboBoxModel<>();

        // TODO Add the description of all regions to regionsModel. For that
        //      use the "desc" or "type" key of the JSONObjects in regionsInfo,
        //      since these give us information about what the factory can create.
        for (JSONObject o : regionsInfo) {
            regionsModel.addElement(o.getString("type"));
        }

        // TODO Create a combobox that uses regionsModel and add it to the dialog.
        JComboBox<String> regionsCombo = new JComboBox<>(regionsModel);
        comboPanel.add(new JLabel("Region type:"));
        comboPanel.add(regionsCombo);

        // TODO Create 4 combobox models for this.fromRowModel, this.toRowModel,
        //      this.fromColModel and this.toColModel.
        this.fromRowModel = new DefaultComboBoxModel<>();
        this.toRowModel = new DefaultComboBoxModel<>();
        this.fromColModel = new DefaultComboBoxModel<>();
        this.toColModel = new DefaultComboBoxModel<>();

        // TODO Create 4 comboboxes that use these models and add them to the dialog.
        fromRow = new JComboBox<>(fromRowModel);
        toRow = new JComboBox<>(toRowModel);
        fromCol = new JComboBox<>(fromColModel);
        toCol = new JComboBox<>(toColModel);

        comboPanel.add(new JLabel("Row from:"));
        comboPanel.add(fromRow);
        comboPanel.add(new JLabel("Row to:"));
        comboPanel.add(toRow);

        comboPanel.add(new JLabel("Col from:"));
        comboPanel.add(fromCol);
        comboPanel.add(new JLabel("Col to:"));
        comboPanel.add(toCol);

        // TODO Create the OK and Cancel buttons and add them to the dialog.
        JButton okBtn = new JButton("OK");
        JButton cancelBtn = new JButton("Cancel");
        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);


        cancelBtn.addActionListener(e -> {
            setVisible(false);
        });

        regionsCombo.addActionListener(e -> {
            int i = regionsCombo.getSelectedIndex();
            JSONObject info = regionsInfo.get(i);
            JSONObject data = info.getJSONObject("data");

            dataTableModel.setRowCount(0);

            for (String key : data.keySet()) {
                Object desc = data.get(key);
                dataTableModel.addRow(new Object[]{key, "", desc});
            }
        });
        regionsCombo.setSelectedIndex(0);
        okBtn.addActionListener(e -> {
            try {
                JSONObject regionData = new JSONObject();

                for (int i = 0; i < dataTableModel.getRowCount(); i++) {
                    String key = (String)dataTableModel.getValueAt(i, 0);
                    String value = (String)dataTableModel.getValueAt(i, 1);

                    if (value != null && !value.isEmpty()) {
                        regionData.put(key, value);
                    }
                }

                int idx = regionsCombo.getSelectedIndex();
                String type = regionsInfo.get(idx).getString("type");

                int rowFrom = Integer.parseInt((String)fromRow.getSelectedItem());
                int rowTo = Integer.parseInt((String)toRow.getSelectedItem());
                int colFrom = Integer.parseInt((String)fromCol.getSelectedItem());
                int colTo = Integer.parseInt((String)toCol.getSelectedItem());

                JSONObject spec = new JSONObject();
                spec.put("type", type);
                spec.put("data", regionData);

                JSONObject region = new JSONObject();
                region.put("row", new org.json.JSONArray().put(rowFrom).put(rowTo));
                region.put("col", new org.json.JSONArray().put(colFrom).put(colTo));
                region.put("spec", spec);

                JSONObject root = new JSONObject();
                root.put("regions", new org.json.JSONArray().put(region));

                ctrl.setRegions(root);

                setVisible(false);

            } catch (Exception ex) {
                ViewUtils.showErrorMsg(ex.getMessage());
            }
        });


        setPreferredSize(new Dimension(700, 400)); // You can use a different size.
        pack();
        setResizable(false);
        setVisible(false);
    }

    public void open(Frame parent) {
        setLocation(//
                parent.getLocation().x + parent.getWidth() / 2 - getWidth() / 2, //
                parent.getLocation().y + parent.getHeight() / 2 - getHeight() / 2);
        pack();
        setVisible(true);
    }

    // TODO The rest of methods.
    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        updateCombos(map);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        updateCombos(map);
    }

    private void updateCombos(MapInfo map) {
        fromRowModel.removeAllElements();
        toRowModel.removeAllElements();
        fromColModel.removeAllElements();
        toColModel.removeAllElements();

        for (int i = 0; i < map.getRows(); i++) {
            fromRowModel.addElement(Integer.toString(i));
            toRowModel.addElement(Integer.toString(i));
        }

        for (int i = 0; i < map.getCols(); i++) {
            fromColModel.addElement(Integer.toString(i));
            toColModel.addElement(Integer.toString(i));
        }
    }

    @Override public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {}
    @Override public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {}
    @Override public void onRegionSet(int row, int col, MapInfo map, simulator.model.RegionInfo r) {}


}
