import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

/**
 * Pruebas unitarias para la clase EBCompany.
 */
public class EBCompanyTest
{
    private EBCompany company;
    private BikeStation station;
    private ElectricBike bike;
    private Location loc;

    @Before
    public void setUp()
    {
        company = new EBCompany("EcoBike Test");
        loc = new Location(2, 2);
        station = new BikeStation("ST01", loc);
        bike = new CommonEB(company, new Location(0, 0), new Location(5, 5), "EB01", 60);
    }

    @After
    public void tearDown()
    {
    }

    /**
     * Prueba la adición correcta de bicicletas y estaciones a la compañía.
     */
    @Test
    public void testAdditionsAndCounts()
    {
        assertEquals(0, company.getBikeStations().size());

        company.addBikeStation(station);
        company.addElectricBike(bike);

        assertEquals(1, company.getBikeStations().size());
        assertEquals(1, company.getSubscribedBikes().size());

        // Comprobamos que no se añaden duplicados o repetidos
        company.addBikeStation(station);
        assertEquals(1, company.getBikeStations().size());
    }

    /**
     * Prueba la búsqueda de estaciones por ID y por ubicación.
     */
    @Test
    public void testFindStations()
    {
        company.addBikeStation(station);

        // Buscar por ID existente e inexistente
        BikeStation foundById = null;
        for (BikeStation s : company.getBikeStations()) {
            if ("ST01".equals(s.getIdStation())) {
                foundById = s;
                break;
            }
        }
        assertNotNull(foundById);

        BikeStation missingById = null;
        for (BikeStation s : company.getBikeStations()) {
            if ("ST99".equals(s.getIdStation())) {
                missingById = s;
                break;
            }
        }
        assertNull(missingById);

        // Buscar por Location existente e inexistente
        assertNotNull(company.getBikeStationAt(loc));
        assertNull(company.getBikeStationAt(new Location(99, 99)));
    }

    /**
     * Prueba el avance de turnos y la simulación del método step().
     */
    @Test
    public void testTurnAndStep()
    {
        assertEquals(0, company.getCurrentTurn());

        company.addElectricBike(bike);
        company.step();

        assertEquals(1, company.getCurrentTurn());
    }

    /**
     * Prueba la ordenación de las bicicletas suscritas por ID.
     */
    @Test
    public void testSortBikesById()
    {
        ElectricBike bike2 = new CommonEB(company, new Location(0, 0), new Location(5, 5), "EB02", 60);
        ElectricBike bikeA = new CommonEB(company, new Location(0, 0), new Location(5, 5), "EB00", 60);

        company.addElectricBike(bike2); // "EB02"
        company.addElectricBike(bikeA); // "EB00"

        List<ElectricBike> ordered = new ArrayList<>(company.getSubscribedBikes());
        assertEquals(2, ordered.size());
        assertEquals("EB00", ordered.get(0).getIdBike());
        assertEquals("EB02", ordered.get(1).getIdBike());
    }

    /**
     * Prueba el reseteo completo de la compañía.
     */
    @Test
    public void testReset()
    {
        company.addBikeStation(station);
        company.addElectricBike(bike);

        assertEquals(1, company.getBikeStations().size());

        company.reset();

        assertEquals(0, company.getBikeStations().size());
        assertEquals(0, company.getSubscribedBikes().size());
        assertEquals(0, company.getCurrentTurn());
    }
}