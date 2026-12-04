package cz.rest.mapper;

import cz.rest.model.Ingredient;
import java.math.BigDecimal;

public class CsvIngredientMapper {
    public Ingredient fromRow(String[] row) {
        return new Ingredient(
                Integer.parseInt(row[0]),
                row[1],
                Integer.parseInt(row[2]),
                row[3],
                new BigDecimal(row[4])
        );
    }
}
