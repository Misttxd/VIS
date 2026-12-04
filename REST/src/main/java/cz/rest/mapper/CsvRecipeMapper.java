package cz.rest.mapper;

import cz.rest.model.Recipe;

public class CsvRecipeMapper {
    public Recipe fromRow(String[] row) {
        return new Recipe(
                Integer.parseInt(row[0]),
                row[1],
                row[2],
                Integer.parseInt(row[3])
        );
    }
}
