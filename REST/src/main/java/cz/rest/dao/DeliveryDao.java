package cz.rest.dao;

import cz.rest.model.Delivery;
import cz.rest.model.StockLevel;
import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;

public interface DeliveryDao {
    List<Delivery> getAllItems();
    List<Delivery> remainingDeliveries();
    List<StockLevel> levels(LocalDate day);
    int receive(Delivery delivery);
    int withdraw(int id, BigDecimal quantity);
    List<Delivery> lockUsable(int ingredientId, LocalDate day);
}
