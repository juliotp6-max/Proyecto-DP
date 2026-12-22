import java.util.Comparator;

/**
 * Compares two {@link BikeStation} objects based on their ID in ascending order.
 * This can be used for sorting lists of Bike stations.
 *
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorBikeStationId implements Comparator<BikeStation>
{
    /**
     * Compares its two {@link BikeStation} arguments for order.
     * The comparison is based on the lexicographical order of their IDs.
     *
     * @param st1 The first bike station to be compared.
     * @param st2 The second bike station to be compared.
     * @return A negative integer, zero, or a positive integer as the first
     * station's ID is less than, equal to, or greater than the second.
     */
    @Override
    public int compare(BikeStation st1, BikeStation st2)
    {
        if (st1 == st2) {
            return 0;
        }
        if (st1 == null) {
            return 1;
        }
        if (st2 == null) {
            return -1;
        }

        // Comparamos los IDs de las estaciones alfabéticamente
        return st1.getIdStation().compareTo(st2.getIdStation());
    }
}