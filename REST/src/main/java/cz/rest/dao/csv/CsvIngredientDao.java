package cz.rest.dao.csv;

import cz.rest.dao.IngredientDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvIngredientMapper;
import cz.rest.model.Ingredient;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvIngredientDao implements IngredientDao {
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvIngredientMapper mapper = new CsvIngredientMapper();

    public CsvIngredientDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<Ingredient> getAllItems() {
        List<Ingredient> cached = identityMap.getList(Ingredient.class, "all");
        if (cached != null) return cached;
        List<Ingredient> result = new ArrayList<>();
        for (String[] row : store.read("ingredient")) result.add(mapper.fromRow(row));
        result.sort(Comparator.comparing(Ingredient::name));
        return identityMap.rememberList(Ingredient.class, "all", result, Ingredient::id);
    }

    @Override
    @Transactional
    public int create(Ingredient ingredient) {
        String name = ingredient.name().trim();
        List<String[]> rows = store.read("ingredient");
        store.uniqueName(rows, name);
        store.requireRow("category", ingredient.categoryId());
        if (!List.of("g", "ml", "ks").contains(ingredient.unit()) || ingredient.minimum().signum() < 0) {
            throw new IllegalArgumentException("Zkontrolujte jednotku a minimální zásobu.");
        }
        int id = store.nextId(rows);
        String[] row = CsvStore.row(id, name, ingredient.categoryId(), ingredient.unit(), ingredient.minimum());
        rows.add(row);
        store.write("ingredient", rows);
        identityMap.put(Ingredient.class, id, mapper.fromRow(row));
        identityMap.forgetList(Ingredient.class, "all");
        return id;
    }
}
