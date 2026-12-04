package cz.rest.dao.csv;

import cz.rest.dao.DeliveryDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvDeliveryMapper;
import cz.rest.model.Delivery;
import cz.rest.model.StockLevel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvDeliveryDao implements DeliveryDao {
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvDeliveryMapper mapper = new CsvDeliveryMapper();

    public CsvDeliveryDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<Delivery> getAllItems() {
        List<Delivery> cached = identityMap.getList(Delivery.class, "all");
        if (cached != null) return cached;
        List<Delivery> result = readDeliveries();
        return identityMap.rememberList(Delivery.class, "all", result, Delivery::id);
    }

    private List<Delivery> readDeliveries() {
        List<Delivery> result = new ArrayList<>();
        for (String[] row : store.read("stock_delivery")) result.add(mapper.fromRow(row));
        result.sort(Comparator.comparing(Delivery::expires).thenComparing(Delivery::id));
        return result;
    }

    @Override
    public List<Delivery> remainingDeliveries() {
        List<Delivery> result = new ArrayList<>();
        for (Delivery item : getAllItems()) {
            if (item.remaining().signum() > 0) result.add(item);
        }
        return result;
    }

    @Override
    public List<StockLevel> levels(LocalDate day) {
        List<StockLevel> result = new ArrayList<>();
        List<Delivery> deliveries = readDeliveries();
        for (String[] ingredient : store.read("ingredient")) {
            int id = Integer.parseInt(ingredient[0]);
            BigDecimal available = BigDecimal.ZERO;
            for (Delivery delivery : deliveries) {
                if (delivery.ingredientId() == id && delivery.remaining().signum() > 0 && !delivery.expires().isBefore(day)) {
                    available = available.add(delivery.remaining());
                }
            }
            boolean low = available.signum() > 0 && available.compareTo(new BigDecimal(ingredient[4])) < 0;
            result.add(new StockLevel(id, ingredient[1], ingredient[3], available, low));
        }
        result.sort(Comparator.comparing(StockLevel::name));
        return result;
    }

    @Override
    @Transactional
    public int receive(Delivery delivery) {
        store.requireRow("ingredient", delivery.ingredientId());
        if (delivery.expires() == null) throw new IllegalArgumentException("Vyplňte expiraci.");
        if (delivery.remaining().signum() <= 0) throw new IllegalArgumentException("Množství musí být kladné.");
        List<String[]> rows = store.read("stock_delivery");
        int id = store.nextId(rows);
        String[] row = CsvStore.row(id, delivery.ingredientId(), delivery.remaining(), delivery.expires());
        rows.add(row);
        store.write("stock_delivery", rows);
        identityMap.put(Delivery.class, id, mapper.fromRow(row));
        identityMap.forgetList(Delivery.class, "all");
        return id;
    }

    @Override
    @Transactional
    public int withdraw(int id, BigDecimal quantity) {
        List<String[]> rows = store.read("stock_delivery");
        for (int i = 0; i < rows.size(); i++) {
            Delivery delivery = mapper.fromRow(rows.get(i));
            if (delivery.id() != id) continue;
            if (quantity.signum() < 0 || delivery.remaining().compareTo(quantity) < 0) return 0;
            BigDecimal remaining = delivery.remaining().subtract(quantity);
            if (remaining.signum() == 0) {
                rows.remove(i);
            } else {
                rows.set(i, CsvStore.row(id, delivery.ingredientId(), remaining, delivery.expires()));
            }
            store.write("stock_delivery", rows);
            identityMap.remove(Delivery.class, id);
            identityMap.forgetList(Delivery.class, "all");
            return 1;
        }
        return 0;
    }

    @Override
    public List<Delivery> lockUsable(int ingredientId, LocalDate day) {
        // Celou přípravu už drží pod zámkem CsvTransactionManager.
        List<Delivery> result = new ArrayList<>();
        for (Delivery delivery : readDeliveries()) {
            if (delivery.ingredientId() == ingredientId && delivery.remaining().signum() > 0 && !delivery.expires().isBefore(day)) {
                result.add(identityMap.remember(Delivery.class, delivery.id(), delivery));
            }
        }
        return result;
    }
}
