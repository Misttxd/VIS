package cz.rest.dao.csv;

import cz.rest.dao.MealPlanDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvMealPlanMapper;
import cz.rest.model.MealPlan;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvMealPlanDao implements MealPlanDao {
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvMealPlanMapper mapper = new CsvMealPlanMapper();

    public CsvMealPlanDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<MealPlan> getAllItems() {
        List<MealPlan> cached = identityMap.getList(MealPlan.class, "all");
        if (cached != null) return cached;
        List<MealPlan> result = new ArrayList<>();
        for (String[] row : store.read("meal_plan")) result.add(mapper.fromRow(row));
        result.sort(Comparator.comparing(MealPlan::day).reversed());
        return identityMap.rememberList(MealPlan.class, "all", result, MealPlan::id);
    }

    @Override
    @Transactional
    public int create(LocalDate day, int userId) {
        store.requireRow("app_user", userId);
        List<String[]> rows = store.read("meal_plan");
        for (String[] row : rows) {
            if (row[1].equals(day.toString()) && Integer.parseInt(row[3]) == userId) {
                throw new IllegalArgumentException("Pro tento den už máš plán.");
            }
        }
        int id = store.nextId(rows);
        String[] row = CsvStore.row(id, day, false, userId);
        rows.add(row);
        store.write("meal_plan", rows);
        identityMap.put(MealPlan.class, id, mapper.fromRow(row));
        identityMap.forgetList(MealPlan.class, "all");
        return id;
    }

    @Override
    public MealPlan getById(int id) {
        MealPlan cached = identityMap.get(MealPlan.class, id);
        if (cached != null) return cached;
        MealPlan plan = mapper.fromRow(store.requireRow("meal_plan", id));
        identityMap.put(MealPlan.class, id, plan);
        return plan;
    }

    @Override
    public MealPlan lockForPreparation(int id) {
        // Vrací aktuální souborový záznam v rámci zamčené CSV transakce.
        return identityMap.remember(MealPlan.class, id, mapper.fromRow(store.requireRow("meal_plan", id)));
    }

    @Override
    @Transactional
    public void markPrepared(int id) {
        List<String[]> rows = store.read("meal_plan");
        for (int i = 0; i < rows.size(); i++) {
            MealPlan plan = mapper.fromRow(rows.get(i));
            if (plan.id() != id) continue;
            String[] updated = CsvStore.row(id, plan.day(), true, plan.userId());
            rows.set(i, updated);
            store.write("meal_plan", rows);
            identityMap.put(MealPlan.class, id, mapper.fromRow(updated));
            return;
        }
        throw new IllegalArgumentException("Plán neexistuje.");
    }
}
