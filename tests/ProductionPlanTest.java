package data.kaysaar.aotd.tot.recipes;

import com.fs.starfarer.api.campaign.econ.Industry;
import java.lang.reflect.Proxy;

/** Availability checks work without a running campaign or a recipe lookup in Vaults. */
public class ProductionPlanTest {
    public static void main(String[] args) {
        Industry industry = (Industry) Proxy.newProxyInstance(Industry.class.getClassLoader(),
                new Class<?>[]{Industry.class}, (proxy, method, values) -> { throw new AssertionError(method); });
        AoTDIndustryRecipePlugin gated = new AoTDIndustryRecipePlugin() {
            @Override public boolean canBeUsed(Industry target) { return false; }
            @Override public String getUnavailableReason(Industry target) { return "Missing technology"; }
        };
        assert AoTDProductionLineManager.getUnavailableReason(new AoTDIndustryRecipePlugin(), industry) == null;
        assert "Missing technology".equals(AoTDProductionLineManager.getUnavailableReason(gated, industry));
        assert AoTDProductionLineManager.getUnavailableReason(gated, null) != null;
    }
}
