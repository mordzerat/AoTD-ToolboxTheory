package data.kaysaar.aotd.tot.ui.customprod.components;

import data.kaysaar.aotd.tot.misc.ToolboxJobs;
import java.util.*;

/** One opening of the production browser. Only the copied values in Input reach the worker. */
final class ProductionLayout {
    record Row(float cost, String design, String size, String type) {}
    record Result(List<Integer> order, LinkedHashMap<String, Integer> designs,
                  LinkedHashMap<String, Integer> sizes, LinkedHashMap<String, Integer> types) {}

    record Input(List<Row> rows, boolean ascending) {
        Input {
            rows = List.copyOf(rows);
        }

        Result compute() {
            List<Integer> order = new ArrayList<>(rows.size());
            for (int i = 0; i < rows.size(); i++) order.add(i);
            Comparator<Integer> price = (a, b) -> Float.compare(rows.get(a).cost(), rows.get(b).cost());
            order.sort(ascending ? price : price.reversed());
            var designs = new LinkedHashMap<String, Integer>();
            var sizes = new LinkedHashMap<String, Integer>();
            var types = new LinkedHashMap<String, Integer>();
            for (int index : order) {
                Row row = rows.get(index);
                designs.merge(row.design(), 1, Integer::sum);
                designs.merge("All Designs", 1, Integer::sum);
                sizes.merge(row.size(), 1, Integer::sum);
                sizes.merge("All Sizes", 1, Integer::sum);
                types.merge(row.type(), 1, Integer::sum);
                types.merge("All Types", 1, Integer::sum);
            }
            return new Result(order, descending(designs), descending(sizes), descending(types));
        }

        private static LinkedHashMap<String, Integer> descending(LinkedHashMap<String, Integer> counts) {
            // Preserve first appearance in price order for categories with equal counts.
            var entries = new ArrayList<>(counts.entrySet());
            entries.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
            var sorted = new LinkedHashMap<String, Integer>();
            for (var entry : entries) sorted.put(entry.getKey(), entry.getValue());
            return sorted;
        }
    }

    private final Input input;
    private final long started = System.nanoTime();
    private Runnable cancel;
    private Result result;

    ProductionLayout(Input input, boolean enabled) {
        this.input = input;
        if (enabled && !input.rows().isEmpty()) {
            cancel = ToolboxJobs.submit(input::compute, value -> result = value, error -> cancel = null);
        }
    }

    boolean ready() {
        return result != null || cancel == null || System.nanoTime() - started >= 50_000_000L;
    }

    Result finish() {
        cancel();
        if (result == null) result = input.compute();
        return result;
    }

    void cancel() {
        if (cancel != null) cancel.run();
        cancel = null;
    }
}
