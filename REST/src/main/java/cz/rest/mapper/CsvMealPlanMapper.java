package cz.rest.mapper;

import cz.rest.model.MealPlan;
import java.time.LocalDate;

public class CsvMealPlanMapper {
    public MealPlan fromRow(String[] row) {
        return new MealPlan(
                Integer.parseInt(row[0]),
                LocalDate.parse(row[1]),
                Boolean.parseBoolean(row[2]),
                Integer.parseInt(row[3])
        );
    }
}
