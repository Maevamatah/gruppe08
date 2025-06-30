package Card;
/**
 * Represents a card with its specific value and color.
 */
public class Card {
    private Value value;
    private Color color;
    /**
     * constructs a card with value and color.
     * @param value  value of  card(can not be null)
     * @param color  color of  card(can not be null)
     */
    public void Card(Value value, Color color) {
        this.value = value;
        this.color = color;
    }

    public Value getValue() {
        return value;
    }

    public void setValue(Value value) {
        this.value = value;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}
