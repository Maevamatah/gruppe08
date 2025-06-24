package Tests;


import Client.Opponents;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpponentsTest {

    @Test
    public void testDefaultOpponentConstructor() {
        Client.Opponents o = new Client.Opponents("O1",0, false);
        assertEquals(0, o.getAmountHand());
        assertFalse(o.hasPushedCard());
    }
    @Test
    public void testInitialValues() {
        Opponents o = new Opponents("O1",4, false);
        Assertions.assertEquals(4, o.getAmountHand());
        Assertions.assertFalse(o.hasPushedCard());
    }
    @Test
    public void testAmountHand() {
        Opponents o = new Opponents("03",3, true);
        o.setAmountHand(5);
        Assertions.assertEquals(5, o.getAmountHand());
    }
    @Test
    public void testSetNegativeAmountHandThrowsException() {
        Opponents o = new Opponents("01",4, false);
        assertThrows(IllegalArgumentException.class, () -> {
            o.setAmountHand(-1);
        });
    }
    @Test
    public void testPushCardStateTransition() {
        Opponents o = new Opponents("04",5, false);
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
        Opponents o = new Opponents("O5",2, false);
        o.setPushedCard(true);
        Assertions.assertTrue(o.hasPushedCard());}
   /* @Test
    public void testSimulatePlayCard() {
        Client.Opponents o = new Client.Opponents(6, false);

        // ce test cest au cas ou on devrait prevoir si le joueur joue. je ne sais pas si ammounthand doit dimminuer
        o.setPushedCard(true);
        o.setAmountHand(o.getAmountHand() - 1);

        assertEquals(5, o.getAmountHand());
        assertTrue(o.hasPushedCard());
    }*/

}