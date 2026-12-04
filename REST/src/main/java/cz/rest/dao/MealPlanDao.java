package cz.rest.dao;

import cz.rest.model.MealPlan;
import java.util.List;
import java.time.LocalDate;

public interface MealPlanDao {
    List<MealPlan> getAllItems();
    int create(LocalDate day, int userId);
    MealPlan getById(int id);
    MealPlan lockForPreparation(int id);
    void markPrepared(int id);
}
