import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public abstract class Dock
{
    private String idDock;
    private int chargingSpeed;
    private float chargingFee;
    private List<ElectricBike> bikesRecharged;
    private float amountCollected;
    private boolean free;

    public static final Comparator<Dock> COMPARADOR_DOCK = Comparator
            .comparing(Dock::getChargingSpeed)
            .reversed()
            .thenComparing(Dock::getChargingFee)
            .thenComparing(Dock::getId);

    public Dock(String id, int speed, float fee)
    {
        this.idDock = id;
        this.chargingSpeed = speed;
        this.chargingFee = fee;
        this.bikesRecharged = new ArrayList<>();
        this.amountCollected = 0.0f;
        this.free = true;
    }

    public String getId()
    {
        return idDock;
    }

    public int getChargingSpeed()
    {
        return chargingSpeed;
    }

    public float getChargingFee()
    {
        return chargingFee;
    }

    public boolean isFree()
    {
        return free;
    }

    public void setFree(boolean free)
    {
        this.free = free;
    }

    public float getAmountCollected()
    {
        return amountCollected;
    }

    public List<ElectricBike> getBikesRecharged()
    {
        return bikesRecharged;
    }

    public int getNumerEVRecharged()
    {
        return bikesRecharged.size();
    }

    public void addBikeRecharged(ElectricBike bike)
    {
        if (bike != null && !bikesRecharged.contains(bike)) {
            bikesRecharged.add(bike);
        }
    }

    public void updateAmountCollected(float amount)
    {
        if (amount > 0) {
            this.amountCollected += amount;
        }
    }

    public abstract boolean isCompatible(ElectricBike bike);

    public float calculateCost(ElectricBike bike, int whCharged)
    {
        return whCharged * chargingFee;
    }

    public float recharge(ElectricBike bike, int whCharged)
    {
        if (bike == null || whCharged <= 0 || !isCompatible(bike)) {
            return 0.0f;
        }
        float cost = calculateCost(bike, whCharged);
        updateAmountCollected(cost);
        addBikeRecharged(bike);
        return cost;
    }

    public float recharge(ElectricBike bike)
    {
        return recharge(bike, chargingSpeed);
    }

    @Override
    public String toString()
    {
        return "(" + getClass().getSimpleName() + ": " + idDock + ", " + chargingSpeed + "wh, "
                + chargingFee + "€, " + getNumerEVRecharged() + ", " + amountCollected + "€)";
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
        Dock other = (Dock) obj;
        return Objects.equals(this.idDock, other.idDock);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(idDock);
    }
}

class StandardDock extends Dock
{
    public StandardDock(String id, int speed, float fee)
    {
        super(id, speed, fee);
    }

    @Override
    public boolean isCompatible(ElectricBike bike)
    {
        return (bike instanceof CommonEB) || (bike instanceof UrbanEB);
    }
}

class PriorityDock extends Dock
{
    public PriorityDock(String id, int speed, float fee)
    {
        super(id, speed, fee);
    }

    @Override
    public boolean isCompatible(ElectricBike bike)
    {
        return bike instanceof PriorityEB;
    }
}

class SolarDock extends Dock
{
    private static final float DISCOUNT_FACTOR = 0.9f;

    public SolarDock(String id, int speed, float fee)
    {
        super(id, speed, fee);
    }

    @Override
    public boolean isCompatible(ElectricBike bike)
    {
        return bike instanceof UrbanEB;
    }

    @Override
    public float calculateCost(ElectricBike bike, int whCharged)
    {
        return whCharged * getChargingFee() * DISCOUNT_FACTOR;
    }
}

class UltraFastDock extends Dock
{
    private static final float SURCHARGE_FACTOR = 1.1f;

    public UltraFastDock(String id, int speed, float fee)
    {
        super(id, speed, fee);
    }

    @Override
    public boolean isCompatible(ElectricBike bike)
    {
        return bike instanceof PremiumEB;
    }

    @Override
    public float calculateCost(ElectricBike bike, int whCharged)
    {
        return whCharged * getChargingFee() * SURCHARGE_FACTOR;
    }
}