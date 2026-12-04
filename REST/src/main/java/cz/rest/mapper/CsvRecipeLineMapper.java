package cz.rest.mapper;

import cz.rest.model.RecipeLine;
import java.math.BigDecimal;

public class CsvRecipeLineMapper {
    public RecipeLine fromRow(String[] row) {
        return new RecipeLine(
                Integer.parseInt(row[1]),
                new BigDecimal(row[2])
        );
    }
}
