package data.kaysaar.aotd.tot.ui.customprod.components;

import java.util.ArrayList;
import java.util.List;

public class ProductionLayoutTest {
    public static void main(String[] args) throws Exception {
        var rows = new ArrayList<>(List.of(
                new ProductionLayout.Row(10, "A", "small", null),
                new ProductionLayout.Row(20, "B", "large", "weapon"),
                new ProductionLayout.Row(20, "C", "large", "ship"),
                new ProductionLayout.Row(0, "A", "small", null)));
        var input = new ProductionLayout.Input(rows, false);
        var ascending = new ProductionLayout.Input(rows, true);
        rows.clear();
        var expected = input.compute();
        assert expected.order().equals(List.of(1, 2, 0, 3));
        assert ascending.compute().order().equals(List.of(3, 0, 1, 2));
        assert List.copyOf(expected.designs().keySet()).equals(List.of("All Designs", "A", "B", "C"));
        assert List.copyOf(expected.sizes().keySet()).equals(List.of("All Sizes", "large", "small"));
        assert expected.types().get(null) == 2 && expected.types().get("All Types") == 4;
        assert new ProductionLayout.Input(List.of(), false).compute().designs().isEmpty();
        var offline = new ProductionLayout(input, true);
        assert offline.ready() && offline.finish().equals(expected);
        if (args.length == 0) return;

        var frame = ProductionSearchTest.campaign();
        var disabled = new ProductionLayout(input, false);
        assert disabled.ready() && disabled.finish().equals(expected);
        var replaced = new ProductionLayout(ascending, true);
        replaced.cancel();
        var current = new ProductionLayout(input, true);
        var result = ProductionLayout.class.getDeclaredField("result");
        result.setAccessible(true);
        for (int i = 0; i < 2000 && result.get(current) == null; i++) {
            frame.advance(0);
            Thread.sleep(1);
        }
        assert result.get(replaced) == null;
        assert expected.equals(result.get(current)) : "no worker result";
        assert current.ready() && current.finish().equals(expected);
        var late = new ProductionLayout(input, true);
        Thread.sleep(55);
        assert late.ready() && result.get(late) == null && late.finish().equals(expected);
    }
}
