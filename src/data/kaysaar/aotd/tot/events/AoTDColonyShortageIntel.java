package data.kaysaar.aotd.tot.events;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.awt.Color;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** One saved commodity bulletin per month, containing the actual local orders. */
public class AoTDColonyShortageIntel extends AoTDTradeDemandIntel {
    private final LinkedHashMap<String, AoTDTradeDemandOrder> orders = new LinkedHashMap<>();
    private boolean published;
    private transient ShortageBulletin bulletin;
    private transient String demandSummary;

    public AoTDColonyShortageIntel(AoTDTradeDemandEvent.Target target) {
        super(target);
    }

    public void addOrder(AoTDTradeDemandOrder order) {
        if (!order.target.commodityId.equals(getEventData().commodityId)) return;
        if (orders.putIfAbsent(order.target.marketId, order) == null) {
            if (bulletin != null) bulletin.cancel();
            bulletin = null;
            demandSummary = null;
            // The order has its final volume and market name before it reaches this report.
            prepareBulletin();
        }
    }

    public Map<String, AoTDTradeDemandOrder> getOrders() {
        return Collections.unmodifiableMap(orders);
    }

    @Override
    public AoTDTradeDemandOrder getOrder() {
        return orders.isEmpty() ? super.getOrder() : orders.values().iterator().next();
    }

    public boolean shouldPublish() {
        if (published || orders.isEmpty()) return false;
        published = true;
        return true;
    }

    @Override
    protected boolean hasExpired() {
        if (orders.isEmpty()) {
            return Global.getSector().getClock().getElapsedDaysSince(getOccurredAt())
                    >= TradeVolatilitySettings.daysPerMonth;
        }
        for (AoTDTradeDemandOrder order : orders.values()) {
            if (order.status == AoTDTradeDemandOrder.Status.PENDING
                    || order.status == AoTDTradeDemandOrder.Status.ACTIVE) return false;
        }
        return true;
    }

    @Override
    protected Color getEventColor() {
        return Misc.getButtonTextColor();
    }

    @Override
    protected Color getEventBackgroundColor() {
        return Misc.getDarkPlayerColor();
    }

    @Override
    protected String getEventHeading() {
        return "Colony Shortage Bulletin";
    }

    private boolean hasActiveOrders() {
        for (AoTDTradeDemandOrder order : orders.values()) {
            if (order.status == AoTDTradeDemandOrder.Status.ACTIVE) return true;
        }
        return false;
    }

    private String getDemandSummary() {
        if (demandSummary != null) return demandSummary;
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (AoTDTradeDemandOrder order : orders.values()) {
            min = Math.min(min, order.target.percent);
            max = Math.max(max, order.target.percent);
        }
        if (orders.isEmpty()) return "No orders";
        demandSummary = "surplus + " + (min == max ? min + "%" : min + "–" + max + "%");
        return demandSummary;
    }

    private ShortageBulletin bulletin() {
        if (bulletin == null) {
            bulletin = new ShortageBulletin(orders.values().stream().map(order ->
                    new ShortageBulletin.Entry(order.target.marketId, AoTDTradeDemandEvent.getScopeName(order.target),
                            order.target.percent, order.additionalRawDemand)).toList());
        }
        return bulletin;
    }

    private void prepareBulletin() {
        if (!orders.isEmpty() && Global.getSettings().getModManager().isModEnabled("xcore")) {
            bulletin().prepare();
        }
    }

    @Override
    public void createIntelInfo(TooltipMakerAPI info, ListInfoMode mode) {
        info.addPara(getName(), getEventColor(), 0f);
        info.addPara("- Affected colonies: %s", 3f, getEventColor(), String.valueOf(orders.size()));
        info.addPara("- Additional demand: %s", 3f, Color.ORANGE, getDemandSummary());
        info.addPara(hasActiveOrders() ? "- Until next allocation" : "- Buying rush ended", Misc.getGrayColor(), 3f);
        // Transient snapshots are absent after loading a campaign.
        if (bulletin == null) prepareBulletin();
    }

    @Override
    protected void createDescription(TooltipMakerAPI tooltip, float width) {
        String illustration = Global.getSettings().getSpriteName("illustrations", "aotd_trade_event");
        if (width >= 600f) {
            TooltipMakerAPI overview = tooltip.beginImageWithText(illustration, 135f, width, true);
            overview.addPara(AoTDTradeDemandEvent.getNarrative(getEventData()), 0f);
            tooltip.addImageWithText(15f);
        } else {
            float imageWidth = Math.min(width, 480f);
            tooltip.addImage(illustration, imageWidth, imageWidth * 300f / 480f, 15f);
            tooltip.addPara(AoTDTradeDemandEvent.getNarrative(getEventData()), 10f);
        }
        tooltip.addSectionHeading("Unscheduled buying rush", getEventColor(), getEventBackgroundColor(), Alignment.MID, 15f);
        tooltip.addPara("These local orders arrived after monthly cargo had been assigned. Buyers absorb each colony's remaining allocated surplus and seek an additional reserve. Independent deliveries can ease the shortage.", 10f);
        tooltip.addPara("Reserve percentages use the larger of each colony's monthly supply or demand. Orders take priority over local industry and end before the next allocation.", Misc.getGrayColor(), 8f);
        tooltip.addSectionHeading("Affected Colonies", getEventColor(), getEventBackgroundColor(), Alignment.MID, 15f);
        for (var row : bulletin().rows()) {
            // Only historical values are cached. Order status can change while the report is visible.
            AoTDTradeDemandOrder order = orders.get(row.marketId());
            tooltip.setParaFontOrbitron();
            tooltip.addPara(row.marketName(), getEventColor(), 12f);
            tooltip.setParaFontDefault();
            tooltip.addPara("Additional demand: %s", 5f, Color.ORANGE, row.description());
            tooltip.addPara("Began: %s", 3f, Misc.getGrayColor(), order.startedOn);
            tooltip.addPara(order.status == AoTDTradeDemandOrder.Status.ACTIVE
                    ? "Until next allocation" : "Buying rush ended", Misc.getGrayColor(), 3f);
        }
        tooltip.addPara("This bulletin records the selected colonies and original order volumes. Later reports for this commodity are recorded separately each month.", Misc.getGrayColor(), 12f);
    }
}
