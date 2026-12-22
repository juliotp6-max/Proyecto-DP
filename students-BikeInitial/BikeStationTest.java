import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

/**
 * Pruebas unitarias para la clase BikeStation.
 */
public class BikeStationTest
{
    private BikeStation station;

    @Before
    public void setUp()
    {
        // Fixture
        station = new BikeStation("CC01", new Location(5, 5));
    }

    @After
    public void tearDown()
    {
    }

    /**
     * Comprueba que la operación para añadir un nuevo dock funciona
     * y mantiene el listado actualizado.
     */
    @Test
    public void testAddDock()
    {
        assertEquals(0, station.getDocks().size());

        Dock d1 = new StandardDock("CC01_01", 40, 0.4f);
        Dock d2 = new StandardDock("CC01_02", 80, 0.8f);

        station.addDock(d1);
        station.addDock(d2);

        assertEquals(2, station.getDocks().size());
        // El dock más rápido (80wh) debe quedar primero tras ordenarse
        List<Dock> docks = new ArrayList<>(station.getDocks());
        assertEquals("CC01_02", docks.get(0).getId());
    }
}