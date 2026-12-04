package cz.rest.dao.csv;

import cz.rest.dao.RecipeDao;
import cz.rest.dao.IdentityMap;
import cz.rest.mapper.CsvRecipeMapper;
import cz.rest.model.Recipe;
import cz.rest.model.Ingredient;
import cz.rest.model.RecipeDetailRow;
import cz.rest.mapper.CsvIngredientMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class CsvRecipeDao implements RecipeDao {
    private final CsvStore store;
    private final IdentityMap identityMap;
    private final CsvRecipeMapper mapper = new CsvRecipeMapper();
    private final CsvIngredientMapper ingredientMapper = new CsvIngredientMapper();

    public CsvRecipeDao(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    @Override
    public List<Recipe> getAllItems() {
        List<Recipe> cached = identityMap.getList(Recipe.class, "all");
        if (cached != null) return cached;
        List<Recipe> result = new ArrayList<>();
        for (String[] row : store.read("recipe")) result.add(mapper.fromRow(row));
        result.sort(Comparator.comparing(Recipe::name));
        return identityMap.rememberList(Recipe.class, "all", result, Recipe::id);
    }

    @Override
    @Transactional
    public int create(Recipe recipe) {
        String name = recipe.name().trim();
        List<String[]> rows = store.read("recipe");
        store.uniqueName(rows, name);
        if (recipe.servings() <= 0 || recipe.instructions() == null || recipe.instructions().isBlank()) {
            throw new IllegalArgumentException("Recept potřebuje postup a kladný počet porcí.");
        }
        int id = store.nextId(rows);
        String[] row = CsvStore.row(id, name, recipe.instructions(), recipe.servings());
        rows.add(row);
        store.write("recipe", rows);
        identityMap.put(Recipe.class, id, mapper.fromRow(row));
        identityMap.forgetList(Recipe.class, "all");
        return id;
    }

    @Override
    public List<RecipeDetailRow> findDetail(int id) {
        Recipe recipe = null;
        for (Recipe item : getAllItems()) {
            if (item.id() == id) recipe = item;
        }
        if (recipe == null) return List.of();
        List<RecipeDetailRow> result = new ArrayList<>();
        for (String[] row : store.read("recipe_ingredient")) {
            if (Integer.parseInt(row[0]) != id) continue;
            Ingredient ingredient = ingredientMapper.fromRow(store.requireRow("ingredient", Integer.parseInt(row[1])));
            String category = store.requireRow("category", ingredient.categoryId())[1];
            result.add(new RecipeDetailRow(recipe.id(), recipe.name(), recipe.instructions(), recipe.servings(),
                    ingredient.id(), ingredient.name(), category, ingredient.unit(), new BigDecimal(row[2])));
        }
        result.sort(Comparator.comparing(RecipeDetailRow::ingredientName));
        if (result.isEmpty()) {
            result.add(new RecipeDetailRow(recipe.id(), recipe.name(), recipe.instructions(), recipe.servings(),
                    null, null, null, null, null));
        }
        return result;
    }
}
