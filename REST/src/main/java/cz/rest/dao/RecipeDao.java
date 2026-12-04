package cz.rest.dao;

import cz.rest.model.Recipe;
import cz.rest.model.RecipeDetailRow;
import java.util.List;

public interface RecipeDao {
    List<Recipe> getAllItems();
    int create(Recipe recipe);
    List<RecipeDetailRow> findDetail(int id);
}
