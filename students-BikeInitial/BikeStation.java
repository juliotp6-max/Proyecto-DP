import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Representa una estación de bicicletas eléctricas con una localización
 * y un conjunto ordenado de dársenas (Dock).
 */
public class BikeStation
{
    private String idStation;
    private Location location;
    private Set<Dock> docks;

    public static final Comparator<BikeStation> COMPARADOR_STATION_ID =
            Comparator.comparing(BikeStation::getIdStation);

    /**
     * Constructor de BikeStation.
     * @param idStation Identificador de 4 caracteres (ej. CC01).
     * @param location Localización de la estación.
     */
    public BikeStation(String idStation, Location location)
    {
        if (idStation == null || location == null) {
            throw new NullPointerException("idStation and location must not be null.");
        }
        this.idStation = idStation;
        this.location = location;
        this.docks = new TreeSet<>(Dock.COMPARADOR_DOCK);
    }

    public String getIdStation()
    {
        return idStation;
    }

    public Location getLocation()
    {
        return location;
    }

    public Set<Dock> getDocks()
    {
        return docks;
    }

    public boolean addDock(Dock dock)
    {
        if (dock == null) {
            return false;
        }
        return docks.add(dock);
    }

    public Dock getFreeDock()
    {
        for (Dock d : docks) {
            if (d.isFree()) {
                return d;
            }
        }
        return null;
    }

    /**
     * Devuelve el primer dock libre compatible con la bicicleta indicada.
     * @param bike Bicicleta eléctrica.
     * @return Primer dock compatible y libre, o null si no hay ninguno.
     */
    public Dock getFirstCompatibleDock(ElectricBike bike)
    {
        for (Dock d : docks) {
            if (d.isFree() && d.isCompatible(bike)) {
                return d;
            }
        }
        return null;
    }

    /**
     * Devuelve el dock libre compatible más barato para la bicicleta indicada
     * (considerando descuento en SolarDock y recargo en UltraFastDock para 1 wh).
     * @param bike Bicicleta eléctrica.
     * @return Dock más barato o null si no hay compatible libre.
     */
    public Dock getCheapestDock(ElectricBike bike)
    {
        Dock best = null;
        float bestUnitCost = Float.MAX_VALUE;
        for (Dock d : docks) {
            if (d.isFree() && d.isCompatible(bike)) {
                float unitCost = d.calculateCost(bike, 1);
                if (unitCost < bestUnitCost) {
                    bestUnitCost = unitCost;
                    best = d;
                }
            }
        }
        return best;
    }

    /**
     * Devuelve el dock libre compatible con mayor velocidad de carga para la bicicleta indicada.
     * @param bike Bicicleta eléctrica.
     * @return Dock más rápido o null si no hay compatible libre.
     */
    public Dock getFastestDock(ElectricBike bike)
    {
        Dock best = null;
        int bestSpeed = Integer.MIN_VALUE;
        for (Dock d : docks) {
            if (d.isFree() && d.isCompatible(bike)) {
                if (d.getChargingSpeed() > bestSpeed) {
                    bestSpeed = d.getChargingSpeed();
                    best = d;
                }
            }
        }
        return best;
    }

    /**
     * Número total de bicicletas recargadas en todos los docks de esta estación.
     * @return Total de bicicletas recargadas.
     */
    public int getTotalBikesRecharged()
    {
        int total = 0;
        for (Dock d : docks) {
            total += d.getNumerEVRecharged();
        }
        return total;
    }

    @Override
    public String toString()
    {
        return "(BikeStation: " + idStation + ", " + getTotalBikesRecharged() + ", " + location + ")";
    }
}