import Game.Card.Value;
import Game.Card.Color;
import Game.Card.Card;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class CardTest {
    @Test
    public void testGet (){
        Card card = new Card (Value.ASS, Color.ROT);
        assertEquals(Value.ASS, card.getValue());
        assertEquals(Color.ROT, card.getColor());

    }

    @Test
    void testTwoIdenticalCardsAreEqual() {
        Card c1 = new Card(Value.KOENIG, Color.GRUEN);
        Card c2 = new Card(Value.KOENIG, Color.GRUEN);

        // equals/hashCode nur prüfen, falls du sie überschrieben hast.
        // Sonst prüfst du Wert und Farbe einzeln:
        assertEquals(c1.getValue(), c2.getValue());
        assertEquals(c1.getColor(), c2.getColor());
    }
    @Test
    void testCardsWithDifferentValueNotEqual() {
        Card c1 = new Card(Value.DAME, Color.SCHWARZ);
        Card c2 = new Card(Value.BUBE, Color.SCHWARZ);

        // Beispielhafter Vergleich – hier darf der Wert NICHT gleich sein
        assertNotEquals(c1.getValue(), c2.getValue());
        assertNotEquals(c1.getColor(), c2.getColor());
    }
    @Test
    void testNullColor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(Value.ZEHN, null));
    }

    @Test
    void testNullValueThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> {
                    new Card(null, Color.GELB);
                });
    }
    @Test
    void testEqualsAndHashCode() {
        Card c1 = new Card(Value.SIEBEN, Color.ROT);
        Card c2 = new Card(Value.SIEBEN, Color.ROT);

        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    void testCardsWithSameColorDifferentValue() {
        Card c1 = new Card(Value.ASS, Color.GRUEN);
        Card c2 = new Card(Value.KOENIG, Color.GRUEN);

        assertNotEquals(c1, c2);
    }

    @Test
    void testCardsWithSameValueDifferentColor() {
        Card c1 = new Card(Value.BUBE, Color.GELB);
        Card c2 = new Card(Value.BUBE, Color.SCHWARZ);

        assertNotEquals(c1, c2);
    }


}