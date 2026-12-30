package data.kaysaar.aotd.tot.ui.economy;

import com.fs.starfarer.api.impl.campaign.ids.Factions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Aggregate the Commodity Data snapshot in the same faction and commodity order as the table. */
record CommodityReport(List<String> factions, List<String> commodities, List<Row> markets, List<Contract> contracts) {
    record Row(String owner, String id, int supply, int demand) {}
    record Contract(String id, int demand, boolean countsForSector) {}

    private static final class Totals {
        int supply, demand;

        void add(Row row) {
            supply += row.supply;
            demand += row.demand;
        }
    }

    String format() {
        Map<String, Map<String, Totals>> totals = new HashMap<>();
        for (String id : factions) totals.put(id, new HashMap<>());
        Map<String, Totals> sector = totals.get(Factions.NEUTRAL);
        Map<String, Totals> player = totals.get(Factions.PLAYER);
        for (Row row : markets) {
            sector.computeIfAbsent(row.id, key -> new Totals()).add(row);
            Map<String, Totals> owner = totals.get(row.owner);
            if (owner != null && owner != sector) owner.computeIfAbsent(row.id, key -> new Totals()).add(row);
        }
        for (Contract contract : contracts) {
            if (player != null) player.computeIfAbsent(contract.id, key -> new Totals()).demand += contract.demand;
            if (contract.countsForSector) sector.computeIfAbsent(contract.id, key -> new Totals()).demand += contract.demand;
        }
        StringBuilder text = new StringBuilder("[AoTD Commodity Data]\nScope\tCommodity\tProduction\tDemand\tNet");
        Totals zero = new Totals();
        for (String faction : factions) {
            String scope = Factions.NEUTRAL.equals(faction) ? "Sector" : faction;
            for (String id : commodities) {
                Totals value = totals.get(faction).getOrDefault(id, zero);
                text.append('\n').append(scope).append('\t').append(id).append('\t').append(value.supply)
                        .append('\t').append(value.demand).append('\t').append(value.supply - value.demand);
            }
        }
        return text.toString();
    }
}
