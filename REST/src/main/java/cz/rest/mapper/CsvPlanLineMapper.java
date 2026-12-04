package cz.rest.mapper;

import cz.rest.model.PlanLine;

public class CsvPlanLineMapper {
    public PlanLine fromRow(String[] row) {
        return new PlanLine(
                Integer.parseInt(row[1]),
                Integer.parseInt(row[2])
        );
    }
}
