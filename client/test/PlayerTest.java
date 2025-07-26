import Player.Player;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private Player player;

    @BeforeEach
    public void setUp() {
        player = new Player("Rahaf");
    }

    @Test
    public void testInitialTricksAndWinPoints() {
        Assertions.assertEquals(0, player.getTricks(), "Tricks should start at 0");
        Assertions.assertEquals(0, player.getWinPoints(), "Win points should start at 0");
    }

    @Test
    public void testAddAndGetTrick() {
        player.addTrick();
        Assertions.assertEquals(1, player.getTricks());
        assertFalse(0==player.getTricks());
        player.addTrick();
        Assertions.assertEquals(2,player.getTricks());

    }

    @Test
    public void testAddThenEmptyTricks() {
        player.addTrick();
        assertFalse(0==player.getTricks());
        player.addTrick();
        player.emptyTricks();
        Assertions.assertEquals(0, player.getTricks());
    }
    @Test
    public void testEmptyThenAddTrick() {
        player.addTrick();
        player.addTrick();
        player.emptyTricks();
        Assertions.assertEquals(0, player.getTricks());
        player.addTrick();
        Assertions.assertEquals(1, player.getTricks());
    }
    @Test
    public void testEmptyTricksWithoutAdd() {
        player.emptyTricks();
        Assertions.assertEquals(0, player.getTricks());
    }


    @Test
    public void testAddWinPoints() {
        assertTrue(0==player.getWinPoints());
        player.addWinPoints(5);
        Assertions.assertEquals(5, player.getWinPoints());
        player.addWinPoints(3);
        Assertions.assertEquals(8, player.getWinPoints());
        assertFalse(13==player.getWinPoints());
    }
    @Test
    public void testAddAndGetWinPoints() {
        Player p = new Player("Rahaf");
        Assertions.assertEquals(0, p.getWinPoints(), "Anfangspunktzahl sollte 0 sein");

        p.addWinPoints(10);
        Assertions.assertEquals(10, p.getWinPoints(), "Nach 10 Punkten sollte Ergebnis 10 sein");

        p.addWinPoints(5);
        Assertions.assertEquals(15, p.getWinPoints(), "Nach weiteren 5 Punkten sollte Ergebnis 15 sein");
        assertFalse(0== p.getWinPoints());
    }
    @Test
    public void testAddNegativeWinPoints() {
        assertThrows(IllegalArgumentException.class, () -> player.addWinPoints(-10));
    }

    @Test
    public void testCumulativeWinPoints() {
        int sum = 0;
        for (int i = 0; i < 100; i++) {
            player.addWinPoints(1);
            sum += 1;
        }
        Assertions.assertEquals(sum, player.getWinPoints());
    }
    @Test
    public void testBlankNameThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Player("   ");
        });
        assertEquals("Jeder Spieler muss einen Name haben", exception.getMessage());
    }

    @Test
    public void testGetNameReturnsCorrectName() {
        Player p = new Player("Rahaf");
        assertEquals("Rahaf", p.getName());
    }

    @Test
    public void testAddZeroWinPointsDoesNotChange() {
        int before = player.getWinPoints();
        player.addWinPoints(0);
        assertEquals(before, player.getWinPoints());
    }




}