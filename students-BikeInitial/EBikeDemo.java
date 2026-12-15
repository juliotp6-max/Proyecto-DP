import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Gestiona la simulación de desplazamientos y recargas de las bicicletas eléctricas
 * sobre la red de estaciones de EBCompany, mostrando información inicial,
 * cada paso de ejecución e información final según el Anexo I.
 */
public class EBikeDemo
{
    public static final int MAXSTEPS = 50;
    public static final DemoType DEMO = DemoType.SIMPLE;

    private EBCompany company;
    private List<ElectricBike> bikes;
    private List<BikeStation> stations;

    /**
     * Comparador para ordenar bicicletas al final por turno de llegada ascendente
     * (las que no han llegado van al final) y, en empate, por idBike ascendente.
     */
    public static final Comparator<ElectricBike> COMPARADOR_ARRIVAL_TURN_THEN_ID = (b1, b2) -> {
        int turnCompare = Integer.compare(b1.getTurn(), b2.getTurn());
        if (turnCompare != 0) {
            return turnCompare;
        }
        return b1.getIdBike().compareTo(b2.getIdBike());
    };

    /**
     * Constructor de EBikeDemo.
     */
    public EBikeDemo()
    {
        this.company = new EBCompany("Compañía EBBike Cáceres");
        this.bikes = new ArrayList<>();
        this.stations = new ArrayList<>();
        reset();
    }

    /**
     * Reinicia la simulación, crea estaciones, docks y bicicletas según DEMO,
     * calcula rutas iniciales y muestra la información inicial.
     */
    public void reset()
    {
        company.reset();
        bikes.clear();
        stations.clear();

        createStationsAndDocks();
        createBikesForDemo(DEMO);

        for (ElectricBike bike : bikes) {
            company.addElectricBike(bike);
        }
        for (BikeStation station : stations) {
            company.addBikeStation(station);
        }

        bikes.sort(ElectricBike.COMPARADOR_EBIKE);
        stations.sort(BikeStation.COMPARADOR_STATION_ID);

        for (ElectricBike bike : bikes) {
            bike.calculateRoute();
        }

        showInitialInfo();
    }

    private void createStationsAndDocks()
    {
        BikeStation cc00 = new BikeStation("CC00", new Location(5, 5));
        cc00.addDock(new StandardDock("CC00_003", 80, 0.8f));
        cc00.addDock(new StandardDock("CC00_002", 60, 0.6f));
        cc00.addDock(new PriorityDock("CC00_001", 40, 0.4f));
        cc00.addDock(new UltraFastDock("CC00_000", 20, 0.2f));

        BikeStation cc01 = new BikeStation("CC01", new Location(15, 15));
        cc01.addDock(new PriorityDock("CC01_002", 80, 0.6f));
        cc01.addDock(new StandardDock("CC01_003", 80, 0.8f));
        cc01.addDock(new UltraFastDock("CC01_001", 60, 0.4f));
        cc01.addDock(new SolarDock("CC01_000", 40, 0.2f));

        BikeStation cc02 = new BikeStation("CC02", new Location(5, 15));
        cc02.addDock(new PriorityDock("CC02_003", 120, 0.8f));
        cc02.addDock(new UltraFastDock("CC02_002", 100, 0.6f));
        cc02.addDock(new SolarDock("CC02_001", 80, 0.4f));
        cc02.addDock(new StandardDock("CC02_000", 20, 0.2f));

        BikeStation cc03 = new BikeStation("CC03", new Location(15, 5));
        cc03.addDock(new UltraFastDock("CC03_003", 140, 0.8f));
        cc03.addDock(new SolarDock("CC03_002", 120, 0.6f));
        cc03.addDock(new StandardDock("CC03_001", 40, 0.4f));
        cc03.addDock(new StandardDock("CC03_000", 20, 0.2f));

        stations.add(cc00);
        stations.add(cc01);
        stations.add(cc02);
        stations.add(cc03);
    }

    private void createBikesForDemo(DemoType type)
    {
        bikes.add(new PriorityEB(company, new Location(1, 1), new Location(20, 20), "EBCC00", 20));
        bikes.add(new CommonEB(company, new Location(1, 1), new Location(20, 20), "EBCC01", 38));

        if (type == DemoType.MEDIUM || type == DemoType.ADVANCED) {
            bikes.add(new UrbanEB(company, new Location(1, 19), new Location(19, 1), "EBCC02", 54));
            bikes.add(new PremiumEB(company, new Location(1, 19), new Location(19, 1), "EBCC03", 68));
            bikes.add(new CommonEB(company, new Location(2, 2), new Location(18, 18), "EBCC04", 40));
        }

        if (type == DemoType.ADVANCED) {
            bikes.add(new PriorityEB(company, new Location(3, 3), new Location(17, 17), "EBCC05", 24));
            bikes.add(new UrbanEB(company, new Location(4, 4), new Location(16, 16), "EBCC06", 48));
            bikes.add(new PremiumEB(company, new Location(0, 10), new Location(19, 10), "EBCC07", 60));
        }
    }

    /**
     * Muestra la información inicial de la compañía, bicicletas, estaciones y docks.
     */
    public void showInitialInfo()
    {
        System.out.println("(Compañía " + company.getName() + ")");
        System.out.println("(-----------------------------------------)");
        System.out.println("(Electric Bikes )");
        System.out.println("(-----------------------------------------)");
        for (ElectricBike bike : company.getSubscribedBikes()) {
            System.out.println(bike.toStringSimple());
        }
        System.out.println("(-----------------------------------------)");
        System.out.println("(Bike Stations )");
        System.out.println("(-----------------------------------------)");
        for (BikeStation station : company.getBikeStations()) {
            System.out.println(station.toString());
            for (Dock dock : station.getDocks()) {
                System.out.println(dock.toString());
            }
        }
        System.out.println("(-----------------------------------------)");
        System.out.println("(Simulation start)");
        System.out.println("(-----------------------------------------)");
    }

    /**
     * Ejecuta la simulación durante MAXSTEPS pasos.
     */
    public void run()
    {
        run(MAXSTEPS);
    }

    /**
     * Ejecuta la simulación durante el número de pasos indicado.
     * @param steps Número de turnos a simular.
     */
    public void run(int steps)
    {
        for (int s = 0; s < steps; s++) {
            step(s);
        }
        showFinalInfo();
    }

    /**
     * Ejecuta un único paso de la simulación correspondiente al turno indicado.
     * @param turnNumber Turno actual de la simulación.
     */
    public void step(int turnNumber)
    {
        company.setCurrentTurn(turnNumber);
        for (ElectricBike bike : company.getSubscribedBikes()) {
            bike.calculateRoute();
            bike.act();
            System.out.println(bike.toString());
        }
    }

    /**
     * Muestra la información final: bicicletas ordenadas por turno de llegada e id,
     * estaciones ordenadas por bicicletas recargadas e id, y (Company Info).
     */
    public void showFinalInfo()
    {
        System.out.println("(-----------------------------------------)");
        System.out.println("(Final information )");
        System.out.println("(-----------------------------------------)");
        System.out.println("(Electric Bikes )");
        System.out.println("(-----------------------------------------)");

        List<ElectricBike> orderedBikes = new ArrayList<>(company.getSubscribedBikes());
        orderedBikes.sort(COMPARADOR_ARRIVAL_TURN_THEN_ID);
        for (ElectricBike bike : orderedBikes) {
            System.out.println(bike.toStringSimple());
            for (Dock d : bike.getDocks()) {
                System.out.println("(Dock: " + d.getId() + ")");
            }
        }

        System.out.println("(-----------------------------------------)");
        System.out.println("(Bike Stations )");
        System.out.println("(-----------------------------------------)");

        List<BikeStation> orderedStations = new ArrayList<>(company.getBikeStations());
        orderedStations.sort(EBCompany.COMPARADOR_STATION_RECHARGED_DESC);
        for (BikeStation station : orderedStations) {
            System.out.println(station.toString());
            for (Dock dock : station.getDocks()) {
                System.out.println(dock.toString());
                for (ElectricBike rechargedBike : dock.getBikesRecharged()) {
                    System.out.println(rechargedBike.toStringSimple());
                }
            }
        }

        System.out.println("(-----------------------------------------)");
        for (String infoLine : company.getCompanyInfoLines()) {
            System.out.println(infoLine);
        }
    }

    /**
     * Guarda una lista de líneas de salida en un fichero de texto.
     * @param filePath Ruta del fichero destino.
     * @param lines Líneas a escribir.
     */
    public static void writeOutputToFile(String filePath, List<String> lines)
    {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al escribir el fichero de salida: " + e.getMessage());
        }
    }

    public static void main(String[] args)
    {
        EBikeDemo demo = new EBikeDemo();
        demo.run();
    }
}