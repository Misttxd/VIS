package cz.rest.dao.csv;

import cz.rest.dao.RecipeIngredientDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvRecipeLineMapper;
import cz.rest.model.RecipeLine;
import cz.rest.model.RecipeDetail;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvRecipeIngredientDao implements RecipeIngredientDao {
    private record LineId(int parentId, int itemId) {}
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvRecipeLineMapper mapper = new CsvRecipeLineMapper();

    public CsvRecipeIngredientDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<RecipeLine> forRecipe(int id) {
        List<RecipeLine> cached = identityMap.getList(RecipeLine.class, id);
        if (cached != null) return cached;
        List<RecipeLine> result = new ArrayList<>();
        for (String[] row : store.read("recipe_ingredient")) {
            if (Integer.parseInt(row[0]) == id) result.add(mapper.fromRow(row));
        }
        result.sort(Comparator.comparingInt(RecipeLine::ingredientId));
        return identityMap.rememberList(RecipeLine.class, id, result, item -> new LineId(id, item.ingredientId()));
    }

    @Override
    @Transactional
    public int create(int recipeId, RecipeLine line) {
        store.requireRow("recipe", recipeId);
        store.requireRow("ingredient", line.ingredientId());
        if (line.quantity().signum() <= 0) throw new IllegalArgumentException("Množství musí být kladné.");
        List<String[]> rows = store.read("recipe_ingredient");
        for (String[] row : rows) {
            if (Integer.parseInt(row[0]) == recipeId && Integer.parseInt(row[1]) == line.ingredientId()) {
                throw new IllegalArgumentException("Položka už je v seznamu.");
            }
        }
        rows.add(CsvStore.row(recipeId, line.ingredientId(), line.quantity()));
        store.write("recipe_ingredient", rows);
        identityMap.put(RecipeLine.class, new LineId(recipeId, line.ingredientId()), line);
        identityMap.forgetList(RecipeLine.class, recipeId);
        identityMap.remove(RecipeDetail.class, recipeId);
        return 1;
    }
}
