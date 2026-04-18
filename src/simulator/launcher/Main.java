package simulator.launcher;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.json.JSONObject;
import org.json.JSONTokener;
import simulator.control.Controller;
import simulator.factories.*;
import simulator.misc.Utils;
import simulator.model.Animal;
import simulator.model.Region;
import simulator.model.SelectionStrategy;
import simulator.model.Simulator;
import simulator.view.MainWindow;

public class Main {

    private enum ExecMode {
        BATCH("batch", "Batch mode"),
        GUI("gui", "Graphical User Interface mode");

        private String tag;
        private String desc;

        private ExecMode(String modeTag, String modeDesc) {
            tag = modeTag;
            desc = modeDesc;
        }

        public String getTag() {
            return tag;
        }

        public String getDesc() {
            return desc;
        }
    }

    // default values for some parameters
    //
    private static final Double DEFAULT_TIME = 10.0; // in seconds

    // some attributes to stores values corresponding to command-line parameters
    //
    private static Double time = null;
    private static String inFile = null;
    private static ExecMode mode = ExecMode.GUI;

    public static Double deltaTime = 0.03;
    private static String outFile = null;
    private static Boolean simpleViewer = false;

    public static BuilderBasedFactory<Animal> animalFactory;
    public static BuilderBasedFactory<Region> regionFactory;
    public static BuilderBasedFactory<
        SelectionStrategy
    > selectionStrategyFactory;

    private static void parseArgs(String[] args) {
        // define the valid command line options
        //
        Options cmdLineOptions = buildOptions();

        // parse the command line as provided in args
        //
        CommandLineParser parser = new DefaultParser();
        try {
            CommandLine line = parser.parse(cmdLineOptions, args);
            parseHelpOption(line, cmdLineOptions);
            parseModeOption(line);
            parseInFileOption(line);
            parseTimeOption(line);
            parseDeltaTimeOption(line);
            parseOutputOption(line);
            parseSimpleViewerOption(line);

            // if there are some remaining arguments, then something wrong is
            // provided in the command line!
            //
            String[] remaining = line.getArgs();
            if (remaining.length > 0) {
                String error = "Illegal arguments:";
                for (String o : remaining) error += (" " + o);
                throw new ParseException(error);
            }
        } catch (ParseException e) {
            System.err.println(e.getLocalizedMessage());
            System.exit(1);
        }
    }

    private static Options buildOptions() {
        Options cmdLineOptions = new Options();

        // delta time
        cmdLineOptions.addOption(
            Option.builder("dt")
                .longOpt("delta-time")
                .hasArg()
                .desc(
                    "A double representing actual time, in seconds, per simulation step. Default value: 0.03."
                )
                .build()
        );

        // help
        cmdLineOptions.addOption(
            Option.builder("h")
                .longOpt("help")
                .desc("Print this message.")
                .build()
        );

        // input file
        cmdLineOptions.addOption(
            Option.builder("i")
                .longOpt("input")
                .hasArg()
                .desc("A configuration file.")
                .build()
        );

        // output
        cmdLineOptions.addOption(
            Option.builder("o")
                .longOpt("output")
                .hasArg()
                .desc("Output file, where output is written.")
                .build()
        );

        // simple viewer
        cmdLineOptions.addOption(
            Option.builder("sv")
                .longOpt("simple-viewer")
                .desc("Show the viewer window in console mode.")
                .build()
        );

        // steps
        cmdLineOptions.addOption(
            Option.builder("t")
                .longOpt("time")
                .hasArg()
                .desc(
                    "A real number representing the total simulation time in seconds. Default value: " +
                        DEFAULT_TIME +
                        "."
                )
                .build()
        );

        //mode
        cmdLineOptions.addOption(
            Option.builder("m")
                .longOpt("mode")
                .hasArg()
                .desc(
                    "Execution Mode. Possible values: 'batch' or 'gui'. Default: 'gui'."
                )
                .build()
        );

        return cmdLineOptions;
    }

    private static void parseDeltaTimeOption(CommandLine line)
        throws ParseException {
        String dt = line.getOptionValue("dt", deltaTime.toString());
        try {
            deltaTime = Double.parseDouble(dt);
            if (deltaTime <= 0) {
                throw new Exception();
            }
        } catch (Exception e) {
            throw new ParseException("Invalid value for delta time: " + dt);
        }
    }

    private static void parseOutputOption(CommandLine line) {
        outFile = line.getOptionValue("o");
    }

    private static void parseSimpleViewerOption(CommandLine line) {
        simpleViewer = line.hasOption("sv");
    }

    private static void parseHelpOption(
        CommandLine line,
        Options cmdLineOptions
    ) {
        if (line.hasOption("h")) {
            HelpFormatter formatter = new HelpFormatter();
            formatter.printHelp(
                Main.class.getCanonicalName(),
                cmdLineOptions,
                true
            );
            System.exit(0);
        }
    }

    private static void parseInFileOption(CommandLine line)
        throws ParseException {
        inFile = line.getOptionValue("i");
        if (mode == ExecMode.BATCH && inFile == null) {
            throw new ParseException(
                "In batch mode an input configuration file is required"
            );
        }
    }

    private static void parseTimeOption(CommandLine line)
        throws ParseException {
        String t = line.getOptionValue("t", DEFAULT_TIME.toString());
        try {
            time = Double.parseDouble(t);
            assert (time >= 0);
        } catch (Exception e) {
            throw new ParseException("Invalid value for time: " + t);
        }
    }

    private static void parseModeOption(CommandLine line)
        throws ParseException {
        String m = line.getOptionValue("m", mode.getTag());
        if (m.equalsIgnoreCase(ExecMode.BATCH.getTag())) {
            mode = ExecMode.BATCH;
        } else if (m.equalsIgnoreCase(ExecMode.GUI.getTag())) {
            mode = ExecMode.GUI;
        } else {
            throw new ParseException("Invalide for mode: " + m);
        }
    }

    private static void initFactories() {
        List<Builder<Region>> regionBuilders = new ArrayList<>();
        regionBuilders.add(new DefaultRegionBuilder());
        regionBuilders.add(new DynamicSupplyRegionBuilder());
        regionFactory = new BuilderBasedFactory<Region>(regionBuilders);

        List<Builder<SelectionStrategy>> selectionStrategyBuilders =
            new ArrayList<>();
        selectionStrategyBuilders.add(new SelectFirstBuilder());
        selectionStrategyBuilders.add(new SelectClosestBuilder());
        selectionStrategyBuilders.add(new SelectYoungestBuilder());
        selectionStrategyFactory = new BuilderBasedFactory<SelectionStrategy>(
            selectionStrategyBuilders
        );

        List<Builder<Animal>> animalBuilders = new ArrayList<>();
        animalBuilders.add(new WolfBuilder(selectionStrategyFactory));
        animalBuilders.add(new SheepBuilder(selectionStrategyFactory));
        animalFactory = new BuilderBasedFactory<Animal>(animalBuilders);
    }

    private static JSONObject loadJSONFile(InputStream in) {
        return new JSONObject(new JSONTokener(in));
    }

    private static void startBatchMode() throws Exception {
        InputStream is = new FileInputStream(new File(inFile));

        JSONObject jsonInput = loadJSONFile(is);

        int width = jsonInput.getInt("width");
        int height = jsonInput.getInt("height");
        int rows = jsonInput.getInt("rows");
        int cols = jsonInput.getInt("cols");

        Simulator simulator = new Simulator(
            cols,
            rows,
            width,
            height,
            animalFactory,
            regionFactory
        );

        Controller controller = new Controller(simulator);
        controller.loadData(jsonInput);

        java.io.OutputStream out = null;
        if (outFile != null) {
            out = new java.io.FileOutputStream(new File(outFile));
        } else {
            out = System.out; //console by default
        }

        controller.run(time, deltaTime, simpleViewer, out);

        if (outFile != null) {
            out.close();
        }
    }

    private static void startGUIMode() throws Exception {
        Simulator simulator;
        if (inFile != null) {
            InputStream is = new FileInputStream(new File(inFile));
            JSONObject jsonInput = loadJSONFile(is);

            int width = jsonInput.getInt("width");
            int height = jsonInput.getInt("height");
            int rows = jsonInput.getInt("rows");
            int cols = jsonInput.getInt("cols");

            simulator = new Simulator(
                cols,
                rows,
                width,
                height,
                animalFactory,
                regionFactory
            );
            Controller ctrl = new Controller(simulator);

            ctrl.loadData(jsonInput);
            SwingUtilities.invokeAndWait(() -> new MainWindow(ctrl));
        } else {
            simulator = new Simulator(
                20,
                15,
                800,
                600,
                animalFactory,
                regionFactory
            );
            Controller ctrl = new Controller(simulator);
            SwingUtilities.invokeAndWait(() -> new MainWindow(ctrl));
        }
    }

    private static void start(String[] args) throws Exception {
        initFactories();
        parseArgs(args);
        switch (mode) {
            case BATCH:
                startBatchMode();
                break;
            case GUI:
                startGUIMode();
                break;
        }
    }

    public static void main(String[] args) {
        Utils.RAND.setSeed(2147483647l);
        try {
            start(args);
        } catch (Exception e) {
            System.err.println("Something went wrong ...");
            System.err.println();
            e.printStackTrace();
        }
    }
}
