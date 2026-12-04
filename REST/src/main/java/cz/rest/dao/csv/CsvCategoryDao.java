package cz.rest.dao.csv;

import cz.rest.dao.CategoryDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvCategoryMapper;
import cz.rest.model.Category;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvCategoryDao implements CategoryDao {
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvCategoryMapper mapper = new CsvCategoryMapper();

    public CsvCategoryDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<Category> getAllItems() {
        List<Category> cached = identityMap.getList(Category.class, "all");
        if (cached != null) return cached;
        List<Category> result = new ArrayList<>();
        for (String[] row : store.read("category")) result.add(mapper.fromRow(row));
        result.sort(Comparator.comparing(Category::name));
        return identityMap.rememberList(Category.class, "all", result, Category::id);
    }

    @Override
    @Transactional
    public int create(String name) {
        name = name.trim();
        List<String[]> rows = store.read("category");
        store.uniqueName(rows, name);
        
        int id = store.nextId(rows);
        String[] row = CsvStore.row(id, name);
        rows.add(row);
        store.write("category", rows);
        identityMap.put(Category.class, id, mapper.fromRow(row));
        identityMap.forgetList(Category.class, "all");
        return id;
    }
}
