package cz.rest.dao;

import cz.rest.model.Category;
import java.util.List;

public interface CategoryDao {
    List<Category> getAllItems();
    int create(String name);
}
