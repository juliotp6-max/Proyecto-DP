import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public abstract class ElectricBike
{
    private EBCompany company;
    private Location location;
    private Location targetLocation;
    private Location rechargingLocation;
    private Dock targetDock;
    private String id;
    private int batteryCapacity;
    private int batteryLevel;
    private int numberOfCharges;
    private float chargesCost;
    private int idleCount;
    private List<Dock> docks;
    private double totalWhCharged;
    private int turn;

    public static final Comparator<ElectricBike> COMPARADOR_EBIKE = Comparator.comparing(ElectricBike::getIdBike);

    public ElectricBike(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        if (company == null || location == null || targetLocation == null) {
            throw new NullPointerException("Company, location, and targetLocation must not be null.");
        }
        this.company = company;
        this.location = location;
        this.targetLocation = targetLocation;
        this.id = id;
        this.batteryCapacity = batteryCapacity;
        this.batteryLevel = batteryCapacity;
        this.rechargingLocation = null;
        this.targetDock = null;
        this.numberOfCharges = 0;
        this.chargesCost = 0.0f;
        this.idleCount = 0;
        this.docks = new ArrayList<>();
        this.totalWhCharged = 0;
        this.turn = Integer.MAX_VALUE;
    }

    public String getIdBike()
    {
        return id;
    }

    public EBCompany getCompany()
    {
        return company;
    }

    public void setLocation(Location location)
    {
        if (location == null) {
            throw new NullPointerException("Location must not be null.");
        }
        this.location = location;
    }

    public Location getTargetLocation()
    {
        return targetLocation;
    }

    public Location getRechargingLocation()
    {
        return rechargingLocation;
    }

    public void setTargetLocation(Location location)
    {
        if (location == null) {
            throw new NullPointerException("Location must not be null.");
        }
        this.targetLocation = location;
    }

    public Location getLocation()
    {
        return location;
    }

    public int getBatteryCapacity()
    {
        return batteryCapacity;
    }

    public int getBatteryLevel()
    {
        return batteryLevel;
    }

    public int getTurn()
    {
        return turn;
    }

    public List<Dock> getDocks()
    {
        return docks;
    }

    protected int getEnergyPerStep()
    {
        return 5;
    }

    protected int getMaxStepsPerTurn()
    {
        return 1;
    }

    protected boolean shouldNotifyCompany()
    {
        return true;
    }

    public void calculateRoute()
    {
        if (enoughBattery(targetLocation)) {
            rechargingLocation = null;
            targetDock = null;
        } else {
            calculateRechargingPosition();
        }
    }

    public String getStringRoute()
    {
        if (rechargingLocation != null) {
            return location + " -> " + rechargingLocation + " -> " + targetLocation;
        }
        return location + " -> " + targetLocation;
    }

    public boolean enoughBattery(Location dest)
    {
        if (location == null || dest == null) {
            return false;
        }
        int distance = location.distance(dest);
        int requiredEnergy = distance * getEnergyPerStep();
        return batteryLevel >= requiredEnergy;
    }

    protected boolean isValidCandidateDock(Dock dock)
    {
        return dock != null && dock.isCompatible(this) && dock.isFree();
    }

    protected abstract SelectedDockOption selectBestDock();

    public void calculateRechargingPosition()
    {
        SelectedDockOption best = selectBestDock();
        if (best != null) {
            rechargingLocation = best.station.getLocation();
            targetDock = best.dock;
        } else {
            rechargingLocation = null;
            targetDock = null;
        }
    }

    public int distanceToTheTargetLocation()
    {
        if (location != null && targetLocation != null) {
            return location.distance(targetLocation);
        }
        return 0;
    }

    public void recharge()
    {
        BikeStation station = company.getBikeStationAt(rechargingLocation);
        if (station == null) {
            return;
        }

        Dock dockToUse = (targetDock != null && station.getDocks().contains(targetDock) && isValidCandidateDock(targetDock))
                ? targetDock
                : findFirstCompatibleFreeDock(station);

        if (dockToUse != null) {
            int whNeeded = batteryCapacity - batteryLevel;
            if (whNeeded > 0) {
                float cost = dockToUse.recharge(this, whNeeded);
                incrementCharges();
                incrementChargesCost(cost);
                totalWhCharged += whNeeded;
                batteryLevel = batteryCapacity;

                int currentTurn = company.getCurrentTurn();
                System.out.println(">>>>(step: " + currentTurn + " " + getClass().getSimpleName() + ": " + id
                        + " recharges: " + whNeeded + "wh at dock: " + dockToUse.getId()
                        + " with cost: " + cost + "€ ********)");

                if (shouldNotifyCompany()) {
                    company.notifyCharge(dockToUse, this);
                }
            }
            if (!docks.contains(dockToUse)) {
                docks.add(dockToUse);
            }
            rechargingLocation = null;
            targetDock = null;
            calculateRoute();
        }
    }

    private Dock findFirstCompatibleFreeDock(BikeStation station)
    {
        Iterator<Dock> it = station.getDocks().iterator();
        while (it.hasNext()) {
            Dock d = it.next();
            if (isValidCandidateDock(d)) {
                return d;
            }
        }
        return null;
    }

    public void incrementCharges()
    {
        numberOfCharges++;
    }

    public void incrementChargesCost(float cost)
    {
        if (cost > 0) {
            chargesCost += cost;
        }
    }

    public void act()
    {
        if (rechargingLocation == null && !enoughBattery(targetLocation)) {
            idleCount++;
            return;
        }

        if (location.equals(targetLocation)) {
            registerArrivalAtTarget();
            return;
        }

        int maxSteps = getMaxStepsPerTurn();
        for (int stepIndex = 0; stepIndex < maxSteps; stepIndex++) {
            Location destination = (rechargingLocation != null) ? rechargingLocation : targetLocation;
            if (location.equals(destination)) {
                break;
            }

            setLocation(location.nextLocation(destination));
            reduceBatteryLevel();

            if (rechargingLocation != null && location.equals(rechargingLocation)) {
                recharge();
                break;
            }
            if (location.equals(targetLocation)) {
                registerArrivalAtTarget();
                break;
            }
        }
    }

    private void registerArrivalAtTarget()
    {
        if (turn == Integer.MAX_VALUE) {
            turn = company.getCurrentTurn();
            System.out.println(">>>>(step: " + turn + " " + getClass().getSimpleName() + ": " + id
                    + " at target destination ********)");
        } else {
            idleCount++;
        }
    }

    public void reduceBatteryLevel()
    {
        batteryLevel -= getEnergyPerStep();
        if (batteryLevel < 0) {
            batteryLevel = 0;
        }
    }

    public String toStringSimple()
    {
        return "(" + getClass().getSimpleName() + ": " + id + ", "
                + batteryCapacity + "wh, "
                + batteryLevel + "wh, "
                + numberOfCharges + ", "
                + chargesCost + "€, "
                + idleCount + ", "
                + location + ", "
                + (rechargingLocation != null ? rechargingLocation + ", " : "")
                + targetLocation + ")";
    }

    @Override
    public String toString()
    {
        int currentTurn = (company != null) ? company.getCurrentTurn() : 0;
        return "(step: " + currentTurn + " " + toStringSimple().substring(1);
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ElectricBike other = (ElectricBike) obj;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(id);
    }

    protected static class SelectedDockOption
    {
        final BikeStation station;
        final Dock dock;

        SelectedDockOption(BikeStation station, Dock dock)
        {
            this.station = station;
            this.dock = dock;
        }
    }
}

class CommonEB extends ElectricBike
{
    public CommonEB(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    @Override
    protected SelectedDockOption selectBestDock()
    {
        SelectedDockOption best = null;
        int minTotalDistance = Integer.MAX_VALUE;

        for (BikeStation station : getCompany().getBikeStations()) {
            if (!station.getLocation().equals(getLocation()) && enoughBattery(station.getLocation())) {
                int totalDist = getLocation().distance(station.getLocation())
                        + station.getLocation().distance(getTargetLocation());
                for (Dock dock : station.getDocks()) {
                    if (isValidCandidateDock(dock) && totalDist < minTotalDistance) {
                        minTotalDistance = totalDist;
                        best = new SelectedDockOption(station, dock);
                    }
                }
            }
        }
        return best;
    }
}

class UrbanEB extends ElectricBike
{
    public UrbanEB(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    @Override
    protected SelectedDockOption selectBestDock()
    {
        SelectedDockOption best = null;
        float lowestFee = Float.MAX_VALUE;

        for (BikeStation station : getCompany().getBikeStations()) {
            if (!station.getLocation().equals(getLocation()) && enoughBattery(station.getLocation())) {
                for (Dock dock : station.getDocks()) {
                    if (isValidCandidateDock(dock)) {
                        float effectiveFee = (dock instanceof SolarDock)
                                ? dock.getChargingFee() * 0.9f
                                : dock.getChargingFee();
                        if (effectiveFee < lowestFee) {
                            lowestFee = effectiveFee;
                            best = new SelectedDockOption(station, dock);
                        }
                    }
                }
            }
        }
        return best;
    }
}

class PremiumEB extends ElectricBike
{
    public PremiumEB(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    @Override
    protected SelectedDockOption selectBestDock()
    {
        SelectedDockOption best = null;
        int highestSpeed = Integer.MIN_VALUE;

        for (BikeStation station : getCompany().getBikeStations()) {
            if (!station.getLocation().equals(getLocation()) && enoughBattery(station.getLocation())) {
                for (Dock dock : station.getDocks()) {
                    if (isValidCandidateDock(dock) && dock.getChargingSpeed() > highestSpeed) {
                        highestSpeed = dock.getChargingSpeed();
                        best = new SelectedDockOption(station, dock);
                    }
                }
            }
        }
        return best;
    }
}

class PriorityEB extends ElectricBike
{
    public PriorityEB(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    @Override
    protected int getMaxStepsPerTurn()
    {
        Location dest = (getRechargingLocation() != null) ? getRechargingLocation() : getTargetLocation();
        if (dest != null && getLocation().distance(dest) == 1) {
            return 1;
        }
        return 2;
    }

    @Override
    protected boolean shouldNotifyCompany()
    {
        return false;
    }

    @Override
    protected SelectedDockOption selectBestDock()
    {
        SelectedDockOption best = null;
        int closestToTarget = Integer.MAX_VALUE;

        for (BikeStation station : getCompany().getBikeStations()) {
            if (!station.getLocation().equals(getLocation()) && enoughBattery(station.getLocation())) {
                int distToTarget = station.getLocation().distance(getTargetLocation());
                for (Dock dock : station.getDocks()) {
                    if (isValidCandidateDock(dock) && distToTarget < closestToTarget) {
                        closestToTarget = distToTarget;
                        best = new SelectedDockOption(station, dock);
                    }
                }
            }
        }
        return best;
    }
}