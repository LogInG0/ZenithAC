package wtf.pawlend.zenithac.check;

import wtf.pawlend.zenithac.ZenithAC;
import wtf.pawlend.zenithac.data.PlayerData;

public class CriticalsCheckA extends Check {

    public CriticalsCheckA(PlayerData playerData) {
        super(playerData, "CriticalsA");
    }

    public void onAttack(boolean onGround) {
        if (!ZenithAC.getInstance().getConfigManager().isCheckEnabled("CriticalsA")) return;

        double deltaY = playerData.getDeltaY();

        if (onGround && deltaY > 0) {
            flag("deltaY:" + deltaY);
        }
    }
}
