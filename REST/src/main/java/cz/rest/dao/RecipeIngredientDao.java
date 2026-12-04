package cz.rest.dao;

import cz.rest.model.RecipeLine;
import java.util.List;

public interface RecipeIngredientDao {
    List<RecipeLine> forRecipe(int id);
    int create(int recipeId, RecipeLine line);
}
