package data.kaysaar.aotd.tot.ui.customprod.components;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.GameState;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Arrays;

/** Run with -ea. Add the "jobs" argument to simulate paused campaign frames with xCORE. */
public class ProductionSearchTest {
    public static void main(String[] args) throws InterruptedException {
        var rows = Arrays.asList("Darter", null, "Dart", "DART", "Dark", "Long Dart", "Zart", "Art", "Drone")
                .stream().toList();
        var query = new ProductionSearch.Query(rows, "  dArt ", 2);
        // Exact ties retain input order. Substrings beat typos. Equal distances sort by name.
        var expected = List.of(2, 3, 0, 5, 7, 4, 6);
        assert query.rank().equals(expected) : query.rank();
        assert new ProductionSearch.Query(rows, "dart", 0).rank().equals(List.of(2, 3, 0, 5));
        var other = new ProductionSearch.Query(rows, "drone", 1);
        assert other.rank().equals(List.of(8));
        assert ProductionSearch.submit(query) == null : "inactive queue";
        if (args.length == 0) return;

        EveryFrameScript frame = campaign();
        ProductionSearch old = ProductionSearch.submit(other);
        old.cancel();
        ProductionSearch latest = ProductionSearch.submit(query);
        for (int i = 0; i < 2000 && latest.resultFor(query) == null; i++) {
            frame.advance(0);
            Thread.sleep(1);
        }
        assert latest.ready() && expected.equals(latest.resultFor(query));
        assert old.resultFor(other) == null : "cancelled search completed";
        assert latest.resultFor(other) == null : "wrong query accepted";
        assert latest.resultFor(new ProductionSearch.Query(List.of("Dart"), query.text(), 2)) == null : "changed rows";
        ProductionSearch delayed = ProductionSearch.submit(other);
        Thread.sleep(110);
        assert delayed.ready() && delayed.resultFor(other) == null : "late search must permit local fallback";
        delayed.cancel();
    }

    public static EveryFrameScript campaign() {
        var loader = SettingsAPI.class.getClassLoader();
        Global.setSettings((SettingsAPI) Proxy.newProxyInstance(loader, new Class<?>[]{SettingsAPI.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getCurrentState" -> GameState.CAMPAIGN;
                    case "getGameVersion" -> "0.98.5a-RC10";
                    case "getInt" -> 0;
                    case "getBoolean" -> true;
                    default -> throw new AssertionError(method);
                }));
        EveryFrameScript[] frame = new EveryFrameScript[1];
        Global.setSector((SectorAPI) Proxy.newProxyInstance(loader, new Class<?>[]{SectorAPI.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("addTransientScript")) frame[0] = (EveryFrameScript) args[0];
                    else if (!method.getName().equals("removeTransientScriptsOfClass")) throw new AssertionError(method);
                    return null;
                }));
        System.setProperty("xcore.status", "off: standalone Jobs API test");
        new xcore.XCorePlugin().onGameLoad(true);
        frame[0].advance(0);
        return frame[0];
    }
}
