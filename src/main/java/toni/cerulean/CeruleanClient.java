package toni.cerulean;

import toni.cerulean.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link Cerulean#init}. Never runs on a dedicated server. */
public final class CeruleanClient {
    private CeruleanClient() {
    }

    public static void init() {
        Cerulean.LOG.info("{} client ready", Cerulean.NAME);
    }
}
