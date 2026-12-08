package toni.cerulean.platform.fabric;

//? fabric {
import toni.cerulean.CeruleanClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CeruleanClient.init();
    }
}
//?}
