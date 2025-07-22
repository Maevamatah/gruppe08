package Tests;

import All.Card;
import All.Color;
import All.Value;
import Client.Self;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SelfTest {
    @Test
    public void testSelfHandInitialization() {
        Card[] hand = new Card[12];
        for (int i = 0; i < 12; i++) {
            hand[i] = new Card(Value.Ass, Color.Rot); // z.B.
        }

        Self self = new Self(hand);
        Assertions.assertEquals(12, self.getHand().length);
        Assertions.assertEquals(Value.Ass, self.getHand()[0].getValue());
    }


    @Test
    public void testGetHandReturnsCorrectArray() {
        Card[] cards = new Card[12];
        cards[0] = new Card(Value.Neun, Color.Schwarz);
        Self self = new Self(cards);
        Assertions.assertEquals(Color.Schwarz, self.getHand()[0].getColor());
    }
    @Test
    public void testSetHandWithInvalidLengthThrowsException() {
        Card[] hand = new Card[10]; // Invalid length
        assertThrows(IllegalArgumentException.class, () -> {
            new Self(hand);
        });
    }
    @Test
    public void testSetAndGetPushedCard() { /* set ersetzt die alte card am ende durch eine neue*/
        Card[] hand = new Card[12];
        for (int i = 0; i < 12; i++) hand[i] = new Card(Value.Ass, Color.Rot);
        Self self = new Self(hand);

        Card card = new Card(Value.Zehn, Color.Gruen);
        self.setPushedCard(card);
        Assertions.assertEquals(Value.Zehn, self.getPushedCard().getValue());
        Assertions.assertEquals(Color.Gruen, self.getPushedCard().getColor());
    }
    @Test
    public void testPushedCardIsNullInitially() {
        Card[] hand = new Card[12];
        for (int i = 0; i < 12; i++) hand[i] = new Card(Value.Sieben, Color.Gelbint);
        Self self = new Self(hand);

        Assertions.assertNull(self.getPushedCard(), "pushedCard ist am Anfang null");
    }
    @Test
    public void testSetHandSuccessfully() { /*einen Hand ersetzen*/
        Card[] initialHand = new Card[12];
        for (int i = 0; i < 12; i++) initialHand[i] = new Card(Value.Dame, Color.Rot);
        Self self = new Self(initialHand);

        Card[] newHand = new Card[12];
        for (int i = 0; i < 12; i++) newHand[i] = new Card(Value.Bube, Color.Gruen);

        self.setHand(newHand);
        Assertions.assertEquals(Value.Bube, self.getHand()[0].getValue());
        Assertions.assertEquals(Color.Gruen, self.getHand()[0].getColor());
    }
    @Test
    public void testSetHandInvalidTooFewThrowsException() { /*wenn man eine valide Hand durch einen Invalid Hand ersetzen will*/
        Card[] shortHand = new Card[5];
        for (int i = 0; i < 5; i++) shortHand[i] = new Card(Value.Koenig, Color.Schwarz);

        Card[] validHand = new Card[12];
        for (int i = 0; i < 12; i++) validHand[i] = new Card(Value.Dame, Color.Gruen);

        Self self = new Self(validHand);

        assertThrows(IllegalArgumentException.class, () -> {
            self.setHand(shortHand);
        });
    }


}