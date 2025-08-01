import Card.Card;
import Card.Color;
import Card.Value;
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
        assertEquals(c1.getColor(), c2.getColor());
    }
    @Test
    void testCardsWithDifferentColorNotEqual() {
        Card c1 = new Card(Value.DAME, Color.SCHWARZ);
        Card c2 = new Card(Value.DAME, Color.GELB);

        // Beispielhafter Vergleich – hier darf der Wert NICHT gleich sein
        assertEquals(c1.getValue(), c2.getValue());
        assertNotEquals(c1.getColor(), c2.getColor());
    }
    @Test
    void testSetValue() {
        Card card = new Card(Value.SIEBEN, Color.ROT);
        assertEquals(Value.SIEBEN, card.getValue());

        card.setValue(Value.ZEHN);
        assertEquals(Value.ZEHN, card.getValue());
    }
    @Test
    void testSetColor() {
        Card card = new Card(Value.NEUN, Color.GRUEN);
        assertEquals(Color.GRUEN, card.getColor());

        card.setColor(Color.SCHWARZ);
        assertEquals(Color.SCHWARZ, card.getColor());
    }
    @Test
    void testSetValueAndColor() {
        Card card = new Card(Value.BUBE, Color.GELB);
        card.setValue(Value.ASS);
        card.setColor(Color.ROT);

        assertEquals(Value.ASS, card.getValue());
        assertEquals(Color.ROT, card.getColor());
    }






}