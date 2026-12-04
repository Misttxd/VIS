package cz.rest.dao.postgres;

import cz.rest.dao.MealPlanItemDao;
import cz.rest.dao.IdentityMap;

import cz.rest.model.PlanLine;
import org.springframework.jdbc.core.simple.JdbcClient;
import java.util.List;

public class PostgresMealPlanItemDao implements MealPlanItemDao {
    private record LineId(int planId, int recipeId) {}

    private final JdbcClient db;
    private final IdentityMap identityMap;

    public PostgresMealPlanItemDao(JdbcClient db, IdentityMap identityMap) {
        this.db = db;
        this.identityMap = identityMap;
    }

    public List<PlanLine> forPlan(int id) {
        // return db.sql("""
        //         SELECT recipe_id, portions FROM meal_plan_item WHERE plan_id = ? ORDER BY recipe_id
        //         """)
        //         .param(id)
        //         .query(PlanLine.class).list();
        List<PlanLine> cached = identityMap.getList(PlanLine.class, id);
        if (cached != null) {
            return cached;
        }
        List<PlanLine> rows = db.sql("""
                SELECT recipe_id, portions FROM meal_plan_item WHERE plan_id = ? ORDER BY recipe_id
                """)
                .param(id)
                .query(PlanLine.class).list();
        return identityMap.rememberList(PlanLine.class, id, rows, row -> new LineId(id, row.recipeId()));
    }

    public int create(int planId, PlanLine line) {
        // return db.sql("""
        //         INSERT INTO meal_plan_item(plan_id, recipe_id, portions) VALUES (?, ?, ?)
        //         """)
        //         .param(planId)
        //         .param(line.recipeId())
        //         .param(line.portions())
        //         .update();
        int inserted = db.sql("""
                INSERT INTO meal_plan_item(plan_id, recipe_id, portions) VALUES (?, ?, ?)
                """)
                .param(planId)
                .param(line.recipeId())
                .param(line.portions())
                .update();
        identityMap.put(PlanLine.class, new LineId(planId, line.recipeId()), line);
        identityMap.forgetList(PlanLine.class, planId);
        return inserted;
    }
}
