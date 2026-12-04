package cz.rest.dao;

import cz.rest.model.PlanLine;
import java.util.List;

public interface MealPlanItemDao {
    List<PlanLine> forPlan(int id);
    int create(int planId, PlanLine line);
}
