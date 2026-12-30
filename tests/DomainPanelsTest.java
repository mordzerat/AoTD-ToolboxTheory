package data.kaysaar.aotd.tot.ui;

import ashlib.data.plugins.coreui.CommandTabMemoryManager;
import com.fs.graphics.util.Fader;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.ui.*;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Exercise AshLib's real fader and tab state paths with stand-ins for the game UI. */
public class DomainPanelsTest {
    public interface Panel extends CustomPanelAPI { Fader getFader(); }

    private static <T> T stub(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static Panel panel() {
        Fader fader = new Fader();
        PositionAPI pos = stub(PositionAPI.class, (proxy, method, values) ->
                method.getName().equals("inTL") ? null : 500f);
        return stub(Panel.class, (proxy, method, values) -> switch (method.getName()) {
            case "getFader" -> fader;
            case "getPosition", "addComponent" -> pos;
            case "createCustomPanel" -> panel();
            case "getPlugin", "removeComponent" -> null;
            default -> throw new AssertionError(method);
        });
    }

    public Object getColoniesPanel() { return this; }

    public static void main(String[] args) {
        var data = new HashMap<String, Object>();
        Global.setSettings(stub(SettingsAPI.class, (proxy, method, values) -> panel()));
        Global.setSector(stub(SectorAPI.class, (proxy, method, values) -> data));
        var built = new ArrayList<String>();
        var buttons = new ArrayList<ButtonAPI>();
        DomainUIPanel domain = new DomainUIPanel(800, 600) {
            @Override public void createButtonsAndMainPanels() {
                for (String label : List.of("Warehouses", "Production Lines", "Commodity Data")) {
                    ButtonAPI button = stub(ButtonAPI.class, (proxy, method, values) -> switch (method.getName()) {
                        case "getText" -> label;
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == values[0];
                        default -> throw new AssertionError(method);
                    });
                    buttons.add(button);
                    deferSection(button, key -> {
                        built.add(label);
                        panelMap.put(key, panel());
                    });
                }
            }
        };
        domain.init("production lines", new DomainPanelsTest());
        assert built.equals(List.of("Production Lines"));
        assert ((Panel) domain.panelMap.get(buttons.get(1))).getFader().isFadedIn();
        domain.resetCurrentPlugin(buttons.get(0));
        assert ((Panel) domain.panelMap.get(buttons.get(1))).getFader().isFadedOut();
        assert CommandTabMemoryManager.getInstance().getTabStates().get("domain").equals("warehouses");
        domain.resetCurrentPlugin(buttons.get(1));
        assert built.equals(List.of("Production Lines", "Warehouses"));
        domain.clearUI(false);
        assert domain.panelMap.isEmpty();
    }
}
