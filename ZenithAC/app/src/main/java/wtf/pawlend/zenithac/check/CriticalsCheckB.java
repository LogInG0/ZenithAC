package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class CriticalsCheckB extends Check {

    public CriticalsCheckB(PlayerData playerData) {
        super(playerData, "CriticalsB");
    }

    public void onAttack() {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("CriticalsB")) return;

        double deltaY = playerData.getDeltaY();

        if (deltaY > 0 && deltaY < 0.1) {
            flag("deltaY:" + deltaY);
        }
    }
}
