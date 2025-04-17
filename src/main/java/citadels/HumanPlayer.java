package citadels;

public class HumanPlayer extends Player {

    public HumanPlayer(boolean isCrowned) {
        super(isCrowned);
    }

    @Override
    public int pickCharacterCard() {
        return 0;
    }

    @Override
    public int gainResources() {
        return 0;
    }

    @Override
    public int useAbility() {
        return 0;
    }
}
