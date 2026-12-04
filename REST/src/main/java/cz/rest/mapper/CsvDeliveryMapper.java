package cz.rest.mapper;

import cz.rest.model.Delivery;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CsvDeliveryMapper {
    public Delivery fromRow(String[] row) {
        return new Delivery(
                Integer.parseInt(row[0]),
                Integer.parseInt(row[1]),
                new BigDecimal(row[2]),
                LocalDate.parse(row[3])
        );
    }
}
