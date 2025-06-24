package Tests;
import All.Color;
import All.Card;
import Server.Player;
import Server.Trick;
import org.junit.jupiter.api.Test;
import All.Value;

import static org.junit.jupiter.api.Assertions.*;

class TrickTest {


    @Test
    public void testCardAmountEmpty() {
        Card[] cards =new Card [3];
        Player[] players=new Player[3];


        Trick trick = new Trick(cards );

        assertEquals(0, trick.getCardAmount(), "Ein neuer Trick sollte 0 Karten enthalten");
    }

    @Test
    public void testCardAmountAfterAddingCards() {
        Card[] cards =new Card [3];
        Player[] players=new Player[3];


        Trick trick = new Trick(cards);

        trick.addCard(new Card( Value.Sechs,Color.Gruen));
        assertEquals(1, trick.getCardAmount());
        assertFalse(0==trick.getCardAmount());

        trick.addCard(new Card( Value.Sieben,Color.Schwarz));
        assertEquals(2, trick.getCardAmount());

        trick.addCard(new Card(Value.Dame,Color.Rot));
        assertEquals(3, trick.getCardAmount());
        assertNotEquals(2, trick.getCardAmount());


    }
    @Test
    public void testAddMoreThanThreeCards() {
        Card[] cards =new Card [3];
        Player[] players=new Player[3];


        Trick trick = new Trick(cards );

        trick.addCard(new Card(Value.Ass,Color.Rot));
        trick.addCard(new Card(Value.Neun,Color.Gruen));
        trick.addCard(new Card(Value.Sechs,Color.Schwarz));
        // Versuchen, eine vierte Karte hinzuzufügen
        trick.addCard(new Card(Value.Acht,Color.Gruen));
        assertEquals(3, trick.getCardAmount(), "Es dürfen maximal 3 Karten im Trick sein");
        trick.addCard(new Card(Value.Bube,Color.Gruen)); // Sollte ignoriert werden

        assertEquals(3, trick.getCardAmount(), "Es dürfen nicht mehr als 3 Karten im Trick sein");
    }
    @Test
    public void testAddNullCard() {
        Trick trick = new Trick(new Card[3]);
        trick.addCard(null); // nulle Karte sollte ignoriert werden

        assertEquals(0, trick.getCardAmount(), "Null-Karte sollte nicht hinzugefügt werden.");
        trick.addCard(new Card(Value.Ass,Color.Rot));
        trick.addCard(null);
        assertEquals(1, trick.getCardAmount());


    }
    @Test
    public void testAddSameCard(){
        Card[] card = new Card[3];
        Card Karte=new Card(Value.Ass,Color.Rot);
        Trick trick = new Trick(card);
        assertEquals(0, trick.getCardAmount());
        trick.addCard(Karte);
        assertEquals(1, trick.getCardAmount());
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            trick.addCard(Karte);
        });

        assertEquals("man darf die gleiche Karte nicht 2 Mal pushen", exception.getMessage());

        }
}