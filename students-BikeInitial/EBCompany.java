import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Gestiona la compañía de bicicletas eléctricas, sus bicicletas suscritas,
 * las estaciones de carga, el turno actual y el registro de notificaciones de carga.
 */
public class EBCompany
{
    private String name;
    private Set<ElectricBike> subscribedBikes;
    private Set<BikeStation> stations;
    private int currentTurn;
    private Map<String, List<ElectricBike>> chargedNotificationsByDockId;
    private Map<String, Dock> notifiedDocksById;

    public static final Comparator<BikeStation> COMPARADOR_STATION_RECHARGED_DESC =
            Comparator.comparingInt(BikeStation::getTotalBikesRecharged)
                    .reversed()
                    .thenComparing(BikeStation::getIdStation);

    /**
     * Constructor de EBCompany.
     * @param name Nombre de la compañía.
     */
    public EBCompany(String name)
    {
        if (name == null) {
            throw new NullPointerException("Company name must not be null.");
        }
        this.name = name;
        this.subscribedBikes = new TreeSet<>(ElectricBike.COMPARADOR_EBIKE);
        this.stations = new TreeSet<>(BikeStation.COMPARADOR_STATION_ID);
        this.currentTurn = 0;
        this.chargedNotificationsByDockId = new TreeMap<>();
        this.notifiedDocksById = new TreeMap<>();
    }

    public String getName()
    {
        return name;
    }

    public Set<ElectricBike> getSubscribedBikes()
    {
        return subscribedBikes;
    }

    public Set<BikeStation> getBikeStations()
    {
        return stations;
    }

    public int getCurrentTurn()
    {
        return currentTurn;
    }

    public void setCurrentTurn(int turn)
    {
        this.currentTurn = turn;
    }

    public boolean addElectricBike(ElectricBike bike)
    {
        if (bike == null) {
            return false;
        }
        return subscribedBikes.add(bike);
    }

    public boolean addBikeStation(BikeStation station)
    {
        if (station == null) {
            return false;
        }
        return stations.add(station);
    }

    public BikeStation getBikeStationAt(Location loc)
    {
        if (loc == null) {
            return null;
        }
        for (BikeStation s : stations) {
            if (loc.equals(s.getLocation())) {
                return s;
            }
        }
        return null;
    }

    /**
     * Registra una notificación de carga realizada en un dock por una bicicleta.
     * Mantiene los docks ordenados por su id y las bicicletas en orden de carga
     * sin duplicar una bicicleta en el mismo dock.
     * @param dock Dock donde se realizó la carga.
     * @param bike Bicicleta que notifica la carga.
     */
    public void notifyCharge(Dock dock, ElectricBike bike)
    {
        if (dock == null || bike == null) {
            return;
        }
        String dockId = dock.getId();
        notifiedDocksById.putIfAbsent(dockId, dock);
        List<ElectricBike> bikesForDock = chargedNotificationsByDockId.computeIfAbsent(dockId, k -> new ArrayList<>());
        if (!bikesForDock.contains(bike)) {
            bikesForDock.add(bike);
        }
    }

    public Map<String, List<ElectricBike>> getChargedNotificationsByDockId()
    {
        return chargedNotificationsByDockId;
    }

    /**
     * Ejecuta un turno de la simulación para todas las bicicletas suscritas
     * en orden creciente por idBike y calcula sus rutas.
     */
    public void step()
    {
        for (ElectricBike bike : subscribedBikes) {
            bike.calculateRoute();
            bike.act();
        }
        currentTurn++;
    }

    /**
     * Reinicia bicicletas, estaciones y registros de notificación de la compañía.
     */
    public void reset()
    {
        subscribedBikes.clear();
        stations.clear();
        chargedNotificationsByDockId.clear();
        notifiedDocksById.clear();
        currentTurn = 0;
    }

    /**
     * Genera las líneas de salida correspondientes a (Company Info).
     * @return Lista de líneas formateadas según Anexo I.
     */
    public List<String> getCompanyInfoLines()
    {
        List<String> lines = new ArrayList<>();
        lines.add("(Company Info)");
        lines.add("(EBCompany: " + name + ")");
        for (Map.Entry<String, List<ElectricBike>> entry : chargedNotificationsByDockId.entrySet()) {
            Dock dock = notifiedDocksById.get(entry.getKey());
            if (dock != null) {
                lines.add(dock.toString());
                for (ElectricBike bike : entry.getValue()) {
                    lines.add(bike.toStringSimple());
                }
            }
        }
        return lines;
    }
}