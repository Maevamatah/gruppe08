package Tests;

import All.Card;
import All.Color;
import All.Value;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class CardTest {
    @Test
    public void testget (){
        Card card = new Card (Value.Ass, Color.Rot);
        assertEquals(Value.Ass, card.getValue());
        assertEquals(Color.Rot, card.getColor());

    }

    @Test
    void testTwoIdenticalCardsAreEqual() {
        Card c1 = new Card(Value.Koenig, Color.Gruen);
        Card c2 = new Card(Value.Koenig, Color.Gruen);

        // equals/hashCode nur prüfen, falls du sie überschrieben hast.
        // Sonst prüfst du Wert und Farbe einzeln:
        assertEquals(c1.getValue(), c2.getValue());
        assertEquals(c1.getColor(), c2.getColor());
    }
    @Test
    void testCardsWithDifferentValueNotEqual() {
        Card c1 = new Card(Value.Dame, Color.Schwarz);
        Card c2 = new Card(Value.Bube, Color.Schwarz);

        // Beispielhafter Vergleich – hier darf der Wert NICHT gleich sein
        assertNotEquals(c1.getValue(), c2.getValue());
        assertNotEquals(c1.getColor(), c2.getColor());
    }
    @Test
    void testNullColor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(Value.Zehn, null));
    }

    @Test
    void testNullValueThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> {
                    new Card((com.sun.jdi.Value) null, Color.Gelbint);
                });
    }

}