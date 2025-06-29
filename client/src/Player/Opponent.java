package Player;

public class Opponent extends Player {
    private int amountHand;
    private boolean pushedCard;

    public Opponent(String name) {
        super(name);
        this.amountHand = 0;
        this.pushedCard = false;
    }

    public int getAmountHand() {
        return amountHand;
    }

    public void setAmountHand(int amountHand) {
        this.amountHand = amountHand;
    }

    public boolean isPushedCard() {
        return pushedCard;
    }

    public void setPushedCard(boolean pushedCard) {
        this.pushedCard = pushedCard;
    }
}
