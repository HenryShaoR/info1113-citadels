package citadels;

public class ComputerPlayer extends Player {

    public ComputerPlayer(boolean isCrowned) {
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
