package data.kaysaar.aotd.tot.scripts.commoditydata;

import com.fs.starfarer.api.campaign.econ.CommodityOnMarketAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.MutableStatWithTempMods;

import java.util.LinkedHashMap;

public class AoTDAvailableStat extends MutableStatWithTempMods {

    private static final String ADDITIONAL_MODIFIERS_KEY = "$aotd_additional_commodity_modifiers";

    AoTDExcDefData data = new AoTDExcDefData();
    private AoTDSupplyDemandData supplyDemandData;

    // Every commodity in every market advances on each campaign step, so the timer
    // lives here instead of in a separate object.
    private transient float dataElapsed;
    private transient float dataInterval;
    private transient int temporaryModVersion;
    private transient boolean hasTemporaryMods;

    public static class SavedAdditionalModifiers {
        public AoTDAdditionalProdData production;
        public AoTDAdditionalProdData demand;

        public SavedAdditionalModifiers() {
        }

        public SavedAdditionalModifiers(AoTDSupplyDemandData data) {
            production = data.additionalProduction;
            demand = data.additionalDemand;
        }
    }

    public AoTDAvailableStat(float base) {
        super(base);
    }

    @SuppressWarnings("unchecked")
    private void linkSavedAdditionalModifiers(CommodityOnMarketAPI commodity) {
        if (commodity == null || commodity.getMarket() == null || supplyDemandData == null) return;

        MarketAPI market = commodity.getMarket();
        Object saved = market.getMemoryWithoutUpdate().get(ADDITIONAL_MODIFIERS_KEY);
        LinkedHashMap<String, SavedAdditionalModifiers> modifiers;

        if (saved instanceof LinkedHashMap) {
            modifiers = (LinkedHashMap<String, SavedAdditionalModifiers>) saved;
        } else {
            modifiers = new LinkedHashMap<>();
            market.getMemoryWithoutUpdate().set(ADDITIONAL_MODIFIERS_KEY, modifiers);
        }

        SavedAdditionalModifiers entry = modifiers.get(commodity.getId());
        if (entry == null) {
            entry = new SavedAdditionalModifiers(supplyDemandData);
            modifiers.put(commodity.getId(), entry);
            return;
        }

        if (entry.production == null) {
            entry.production = supplyDemandData.additionalProduction;
        } else if (supplyDemandData.additionalProduction != entry.production) {
            supplyDemandData.additionalProduction = entry.production;
            temporaryModVersion = 0;
        }

        if (entry.demand == null) {
            entry.demand = supplyDemandData.additionalDemand;
        } else if (supplyDemandData.additionalDemand != entry.demand) {
            supplyDemandData.additionalDemand = entry.demand;
            temporaryModVersion = 0;
        }
    }

    public AoTDSupplyDemandData getSupplyDemandData(CommodityOnMarketAPI commodity) {
        return getSupplyDemandData(commodity, true);
    }

    public AoTDSupplyDemandData getSupplyDemandData(
            CommodityOnMarketAPI commodity,
            boolean initializeValues
    ) {
        boolean created = false;

        if (supplyDemandData == null) {
            supplyDemandData = new AoTDSupplyDemandData(commodity.getId());
            created = true;
        }

        // The market's saved memory owns these modifiers. Commodity objects can be
        // reconstructed, but this reference remains persistent for that market.
        linkSavedAdditionalModifiers(commodity);

        if (created) {
            supplyDemandData.getEconSpec();

            if (initializeValues) {
                supplyDemandData.updateSupplyDemandData(commodity.getMarket());
            }
        }

        return supplyDemandData;
    }

    public AoTDSupplyDemandData getSupplyDemandDataIfInitialized() {
        return supplyDemandData;
    }

    public AoTDExcDefData getData() {
        return data;
    }

    @Override
    public void advance(float days) {
        super.advance(days);

        if (dataInterval == 0f) dataInterval = nextInterval();
        dataElapsed += days;
        boolean flush = dataElapsed >= dataInterval;

        int version = AoTDAdditionalProdData.getTemporaryModVersion();
        if (version != temporaryModVersion) {
            temporaryModVersion = version;
            hasTemporaryMods = findTemporaryMods();
        }
        if (!flush && !hasTemporaryMods) return;

        if (flush) {
            float elapsedDays = dataElapsed;
            dataElapsed = 0f;
            dataInterval = nextInterval();
            if (!data.excess.getMods().isEmpty()) data.excess.advance(elapsedDays);
            if (!data.deficit.getMods().isEmpty()) data.deficit.advance(elapsedDays);
        }

        if (supplyDemandData != null) {
            supplyDemandData.additionalDemand.advanceIfNeeded(days, flush);
            supplyDemandData.additionalProduction.advanceIfNeeded(days, flush);
            if (hasTemporaryMods) hasTemporaryMods = findTemporaryMods();
        }
    }

    private boolean findTemporaryMods() {
        return supplyDemandData != null
                && (supplyDemandData.additionalDemand.hasTemporaryMods()
                || supplyDemandData.additionalProduction.hasTemporaryMods());
    }

    private static float nextInterval() {
        return 0.1f + 0.1f * (float) Math.random();
    }
}
