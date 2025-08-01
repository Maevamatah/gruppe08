/*import Game.Card.Card;
import Game.Card.Trick;
import Game.Players.Player;
import org.junit.jupiter.api.Test;
import Game.Card.Color;
import Game.Card.Value;

import static org.junit.jupiter.api.Assertions.*;

class TrickTest {


    @Test
    public void testCardAmountEmpty() {
        Player[] players=new Player[3];


        Trick trick = new Trick();

        assertEquals(0, trick.getCardsAmount(), "Ein neuer Trick sollte 0 Karten enthalten");
    }

    @Test
    public void testCardAmountAfterAddingCards() {
        Player[] players=new Player[3];


        Trick trick = new Trick();

        trick.addCard(new Card( Value.SECHS,Color.GRUEN));
        assertEquals(1, trick.getCards().size());
        assertFalse(0==trick.getCardsAmount());

        trick.addCard(new Card( Value.SIEBEN,Color.SCHWARZ));
        assertEquals(2, trick.getCardsAmount());

        trick.addCard(new Card(Value.DAME,Color.ROT));
        assertEquals(3, trick.getCardsAmount());
        assertNotEquals(2, trick.getCardsAmount());


    }
    @Test
    public void testAddMoreThanThreeCards() {
        Player[] players=new Player[3];


        Trick trick = new Trick();

        trick.addCard(new Card(Value.ASS,Color.ROT));
        trick.addCard(new Card(Value.NEUN,Color.GRUEN));
        trick.addCard(new Card(Value.SECHS,Color.SCHWARZ));
        // Versuchen, eine vierte Karte hinzuzufügen
        trick.addCard(new Card(Value.ACHT,Color.GRUEN));
        assertEquals(3, trick.getCardsAmount(), "Es dürfen maximal 3 Karten im Trick sein");
        trick.addCard(new Card(Value.BUBE,Color.GRUEN)); // Sollte ignoriert werden

        assertEquals(3, trick.getCardsAmount(), "Es dürfen nicht mehr als 3 Karten im Trick sein");
    }
    @Test
    public void testAddNullCard() {
        Trick trick = new Trick();
        trick.addCard(null); // null Karte sollte ignoriert werden

        assertEquals(0, trick.getCardsAmount(), "Null-Karte sollte nicht hinzugefügt werden.");
        trick.addCard(new Card(Value.ASS,Color.ROT));
        trick.addCard(null);
        assertEquals(1, trick.getCardsAmount());


    }
    @Test
    public void testAddSameCard(){
        Card Karte=new Card(Value.ASS,Color.ROT);
        Trick trick = new Trick();
        assertEquals(0, trick.getCardsAmount());
        trick.addCard(Karte);
        assertEquals(1, trick.getCardsAmount());
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            trick.addCard(Karte);
        });

        assertEquals("man darf die gleiche Karte nicht 2 Mal pushen", exception.getMessage());

        }
    @Test
    public void testGetCardsIsNotSafeCopy() {
        Trick trick = new Trick();
        Card c1 = new Card(Value.NEUN, Color.SCHWARZ);
        trick.addCard(c1);

        Card[] cards = trick.getCards();
        cards[0] = null; 

        assertEquals(0, trick.getCardsAmount(),
                "Wenn getCards() keine Kopie zurückgibt, kann das Array extern manipuliert werden");
    }

}*/