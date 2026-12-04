package cz.rest.dao.csv;

import cz.rest.dao.MealPlanItemDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvPlanLineMapper;
import cz.rest.model.PlanLine;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvMealPlanItemDao implements MealPlanItemDao {
    private record LineId(int parentId, int itemId) {}
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvPlanLineMapper mapper = new CsvPlanLineMapper();

    public CsvMealPlanItemDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<PlanLine> forPlan(int id) {
        List<PlanLine> cached = identityMap.getList(PlanLine.class, id);
        if (cached != null) return cached;
        List<PlanLine> result = new ArrayList<>();
        for (String[] row : store.read("meal_plan_item")) {
            if (Integer.parseInt(row[0]) == id) result.add(mapper.fromRow(row));
        }
        result.sort(Comparator.comparingInt(PlanLine::recipeId));
        return identityMap.rememberList(PlanLine.class, id, result, item -> new LineId(id, item.recipeId()));
    }

    @Override
    @Transactional
    public int create(int planId, PlanLine line) {
        store.requireRow("meal_plan", planId);
        store.requireRow("recipe", line.recipeId());
        if (line.portions() <= 0) throw new IllegalArgumentException("Množství musí být kladné.");
        List<String[]> rows = store.read("meal_plan_item");
        for (String[] row : rows) {
            if (Integer.parseInt(row[0]) == planId && Integer.parseInt(row[1]) == line.recipeId()) {
                throw new IllegalArgumentException("Položka už je v seznamu.");
            }
        }
        rows.add(CsvStore.row(planId, line.recipeId(), line.portions()));
        store.write("meal_plan_item", rows);
        identityMap.put(PlanLine.class, new LineId(planId, line.recipeId()), line);
        identityMap.forgetList(PlanLine.class, planId);
        
        return 1;
    }
}
