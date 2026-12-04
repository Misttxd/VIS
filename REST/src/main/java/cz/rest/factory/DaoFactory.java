package cz.rest.factory;

import cz.rest.dao.*;
import cz.rest.dao.csv.*;
import cz.rest.dao.postgres.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class DaoFactory {
    private final CategoryDao categories;
    private final IngredientDao ingredients;
    private final DeliveryDao deliveries;
    private final RecipeDao recipes;
    private final RecipeIngredientDao recipeIngredients;
    private final MealPlanDao plans;
    private final MealPlanItemDao planItems;
    private final UserDao users;
    private CsvStore csv;

    public DaoFactory(@Value("${rest.storage}") String storage,
                      @Value("${rest.csv-directory}") String directory,
                      IdentityMap identityMap, ObjectProvider<JdbcClient> jdbc) {
        if (storage.equals("csv")) {
            csv = new CsvStore(directory);
            categories = new CsvCategoryDao(csv, identityMap);
            ingredients = new CsvIngredientDao(csv, identityMap);
            deliveries = new CsvDeliveryDao(csv, identityMap);
            recipes = new CsvRecipeDao(csv, identityMap);
            recipeIngredients = new CsvRecipeIngredientDao(csv, identityMap);
            plans = new CsvMealPlanDao(csv, identityMap);
            planItems = new CsvMealPlanItemDao(csv, identityMap);
            users = new CsvUserDao(csv);
        } else if (storage.equals("postgres")) {
            JdbcClient db = jdbc.getObject();
            categories = new PostgresCategoryDao(db, identityMap);
            ingredients = new PostgresIngredientDao(db, identityMap);
            deliveries = new PostgresDeliveryDao(db, identityMap);
            recipes = new PostgresRecipeDao(db, identityMap);
            recipeIngredients = new PostgresRecipeIngredientDao(db, identityMap);
            plans = new PostgresMealPlanDao(db, identityMap);
            planItems = new PostgresMealPlanItemDao(db, identityMap);
            users = new PostgresUserDao(db);
        } else {
            throw new IllegalArgumentException("rest.storage musí být postgres nebo csv.");
        }
    }

    @Bean public CategoryDao categoryDao() { return categories; }
    @Bean public IngredientDao ingredientDao() { return ingredients; }
    @Bean public DeliveryDao deliveryDao() { return deliveries; }
    @Bean public RecipeDao recipeDao() { return recipes; }
    @Bean public RecipeIngredientDao recipeIngredientDao() { return recipeIngredients; }
    @Bean public MealPlanDao mealPlanDao() { return plans; }
    @Bean public MealPlanItemDao mealPlanItemDao() { return planItems; }
    @Bean public UserDao userDao() { return users; }

    @Bean
    @Profile("csv")
    public PlatformTransactionManager transactionManager() {
        return new CsvTransactionManager(csv);
    }
}
