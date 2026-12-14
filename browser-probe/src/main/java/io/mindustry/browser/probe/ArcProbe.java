package io.mindustry.browser.probe;

import arc.struct.Seq;
import org.teavm.jso.JSBody;

/**
 * Minimal compatibility gate: compile and execute a small part of the exact
 * Arc dependency selected by the Mindustry root build using TeaVM.
 *
 * This is not the game port. It proves only that the pinned Arc artifact and
 * TeaVM toolchain can be combined before the full browser backend is added.
 */
public final class ArcProbe {
    private ArcProbe() {
    }

    public static void main(String[] args) {
        Seq<String> sectors = Seq.with("Ground Zero", "Frozen Forest", "The Craters");
        show("TeaVM + pinned Arc probe passed. First sector: " + sectors.get(0)
            + "; Arc Seq size: " + sectors.size + ".");
    }

    @JSBody(params = {"message"}, script = "document.getElementById('status').textContent = message;")
    private static native void show(String message);
}
