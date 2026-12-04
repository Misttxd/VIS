package cz.rest.mapper;

import cz.rest.model.Category;

public class CsvCategoryMapper {
    public Category fromRow(String[] row) {
        return new Category(
                Integer.parseInt(row[0]),
                row[1]
        );
    }
}
