package io.mindustry.browser;

import arc.Core;
import arc.Events;
import arc.backend.teavm.TeaApplication;
import arc.backend.teavm.TeaAssetBridge;
import arc.backend.teavm.TeaFiles;
import arc.backend.teavm.TeaLocalStorageBridge;
import arc.backend.teavm.TeaRuntime;
import arc.func.Cons;
import mindustry.ClientLauncher;
import mindustry.net.Host;
import mindustry.net.Net.NetProvider;
import mindustry.net.NetConnection;
import mindustry.game.EventType.ClientLoadEvent;
import org.teavm.jso.JSBody;

import java.io.IOException;
import java.util.Collections;

/** Entry point for the browser build of the actual Mindustry client. */
public final class MindustryBrowserLauncher {
    private MindustryBrowserLauncher() {
    }

    public static void main(String[] args) {
        try {
            // Must be the first Arc runtime configuration call.
            TeaRuntime.configure();

            TeaFiles files = new TeaFiles();
            TeaAssetBridge.populate(files.getAssetStore());
            TeaLocalStorageBridge.hydrate(files.getLocalStore());

            BrowserClient client = new BrowserClient(files);
            new TeaApplication("game-canvas", client, files);
            showStatus("Mindustry is starting…");
        } catch (Throwable error) {
            showError(error.getClass().getName() + ": " + error.getMessage());
        }
    }

    @JSBody(params = {"message"}, script =
        "var node = document.getElementById('boot-status'); if(node){node.textContent=message;node.dataset.state='loading';}")
    private static native void showStatus(String message);

    @JSBody(params = {"message"}, script =
        "var node = document.getElementById('boot-status'); if(node){node.textContent=message;node.dataset.state='ready';setTimeout(function(){node.hidden=true;document.body.dataset.playing='';},1200);}")
    private static native void showReady(String message);

    @JSBody(params = {"message"}, script =
        "var node = document.getElementById('boot-status'); if(node){node.textContent='Boot error: '+message;node.dataset.state='error';}")
    private static native void showError(String message);

    /**
     * The browser build starts as a single-player client. JVM mods and native
     * socket multiplayer are intentionally not loaded by this first port stage.
     */
    private static final class BrowserClient extends ClientLauncher {
        private final TeaFiles files;

        BrowserClient(TeaFiles files) {
            this.files = files;
            Events.on(ClientLoadEvent.class, event -> showReady("Mindustry loaded"));
        }

        @Override
        protected void loadModScripts() {
            // JVM/Rhino mod scripts are not part of the browser runtime.
        }

        @Override
        protected void queueModAssets() {
            // External JVM mods are not loaded in this browser build.
        }

        @Override
        protected void initializeMods() {
            // No external mods were loaded.
        }

        @Override
        public NetProvider getNet() {
            return new BrowserNetProvider();
        }

        @Override
        public void update() {
            super.update();
            TeaLocalStorageBridge.flush(files.getLocalStore());
        }
    }

    /** Explicitly reports unsupported networking instead of loading JVM sockets. */
    private static final class BrowserNetProvider implements NetProvider {
        @Override
        public void connectClient(String ip, int port, Runnable success) throws IOException {
            throw new IOException("Multiplayer networking is not enabled in this browser build.");
        }

        @Override
        public void sendClient(Object object, boolean reliable) {
        }

        @Override
        public void disconnectClient() {
        }

        @Override
        public void discoverServers(Cons<Host> callback, Runnable done) {
            done.run();
        }

        @Override
        public void pingHost(String address, int port, Cons<Host> valid, Cons<Exception> failed) {
            failed.get(new IOException("Server discovery is not available in this browser build."));
        }

        @Override
        public void hostServer(int port) throws IOException {
            throw new IOException("Hosting is not enabled in this browser build.");
        }

        @Override
        public Iterable<? extends NetConnection> getConnections() {
            return Collections.emptyList();
        }

        @Override
        public void closeServer() {
        }
    }
}
