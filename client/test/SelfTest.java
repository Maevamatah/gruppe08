import Card.Card;
import Player.Self;
import Card.Value;
import Card.Color;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SelfTest {
    @Test
    public void testSelfHandInitialization() {
        Card[] hand = new Card[12];
        for (int i = 0; i < 12; i++) {
            hand[i] = new Card(Value.ASS, Color.ROT); // z.B.
        }

        Self self = new Self("Test");
        self.setHand(hand);
        Assertions.assertEquals(12, self.getHand().length);
        Assertions.assertEquals(Value.ASS, self.getHand()[0].getValue());
    }


    @Test
    public void testGetHandReturnsCorrectArray() {
        Card[] cards = new Card[12];
        cards[0] = new Card(Value.NEUN, Color.SCHWARZ);
        Self self = new Self("Test");
        self.setHand(cards);
        Assertions.assertEquals(Color.SCHWARZ, self.getHand()[0].getColor());
    }
    @Test
    public void testSetHandWithInvalidLengthThrowsException() {
        Card[] hand = new Card[10]; // Invalid length
        assertThrows(IllegalArgumentException.class, () -> {
            new Self("Test").setHand(hand);
        });
    }
    @Test
    public void testSetAndGetPushedCard() { /* set ersetzt die alte card am Ende durch eine neue*/
        Card[] hand = new Card[12];
        for (int i = 0; i < 12; i++) hand[i] = new Card(Value.ASS, Color.ROT);
        Self self = new Self("Test");
        self.setHand(hand);

        Card card = new Card(Value.ZEHN, Color.GRUEN);
        self.setPushedCard(card);
        Assertions.assertEquals(Value.ZEHN, self.getPushedCard().getValue());
        Assertions.assertEquals(Color.GRUEN, self.getPushedCard().getColor());
    }
    @Test
    public void testPushedCardIsNullInitially() {
        Card[] hand = new Card[12];
        for (int i = 0; i < 12; i++) hand[i] = new Card(Value.SIEBEN, Color.GELB);
        Self self = new Self("Test");
        self.setHand(hand);

        Assertions.assertNull(self.getPushedCard(), "pushedCard ist am Anfang null");
    }
    @Test
    public void testSetHandSuccessfully() { /*eine Hand ersetzen*/
        Card[] initialHand = new Card[12];
        for (int i = 0; i < 12; i++) initialHand[i] = new Card(Value.DAME, Color.ROT);
        Self self = new Self("Test");
        self.setHand(initialHand);

        Card[] newHand = new Card[12];
        for (int i = 0; i < 12; i++) newHand[i] = new Card(Value.BUBE, Color.GRUEN);

        self.setHand(newHand);
        Assertions.assertEquals(Value.BUBE, self.getHand()[0].getValue());
        Assertions.assertEquals(Color.GRUEN, self.getHand()[0].getColor());
    }
    @Test
    public void testSetHandInvalidTooFewThrowsException() { /*wenn man eine valide Hand durch einen Invalid Hand ersetzen will*/
        Card[] shortHand = new Card[5];
        for (int i = 0; i < 5; i++) shortHand[i] = new Card(Value.KOENIG, Color.SCHWARZ);

        Card[] validHand = new Card[12];
        for (int i = 0; i < 12; i++) validHand[i] = new Card(Value.DAME, Color.GRUEN);

        Self self = new Self("Test");
        self.setHand(validHand);

        assertThrows(IllegalArgumentException.class, () -> {
            self.setHand(shortHand);
        });
    }


}