import Player.Opponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpponentTest {

    @Test
    public void testDefaultOpponentConstructor() {
        Opponent o = new Opponent("O1");
        o.setAmountHand(0);
        o.setPushedCard(false);
        assertEquals(0, o.getAmountHand());
        assertFalse(o.hasPushedCard());
    }
    @Test
    public void testInitialValues() {
        Opponent o = new Opponent("O1");
        o.setAmountHand(4);
        o.setPushedCard(false);
        Assertions.assertEquals(4, o.getAmountHand());
        Assertions.assertFalse(o.hasPushedCard());
    }
    @Test
    public void testAmountHand() {
        Opponent o = new Opponent("03");
        o.setAmountHand(3);
        o.setPushedCard(true);
        o.setAmountHand(5);
        Assertions.assertEquals(5, o.getAmountHand());
    }
    @Test
    public void testSetNegativeAmountHandThrowsException() {
        Opponent o = new Opponent("01");
        o.setAmountHand(4);
        o.setPushedCard(false);
        assertThrows(IllegalArgumentException.class, () -> {
            o.setAmountHand(-1);
        });
    }
    @Test
    public void testPushCardStateTransition() {
        Opponent o = new Opponent("04");
        o.setAmountHand(5);
        o.setPushedCard(false);
        Assertions.assertFalse(o.hasPushedCard());
        //eine Karte wird gepusht
        o.setPushedCard(true);
        Assertions.assertTrue(o.hasPushedCard());

        //Dann auf false für die nächste Runde zurücksetzen
        o.setPushedCard(false);
        Assertions.assertFalse(o.hasPushedCard());
    }
    @Test
    public void testPushedCard() {
        Opponent o = new Opponent("O5");
        o.setAmountHand(3);
        o.setPushedCard(false);
        o.setPushedCard(true);
        Assertions.assertTrue(o.hasPushedCard());}
   /* @Test
    public void testSimulatePlayCard() {
        Client.Opponent o = new Client.Opponent(6, false);

        // ce test cest au cas ou on devrait prevoir si le joueur joue. je ne sais pas si ammounthand doit dimminuer
        o.setPushedCard(true);
        o.setAmountHand(o.getAmountHand() - 1);

        assertEquals(5, o.getAmountHand());
        assertTrue(o.hasPushedCard());
    }*/

}