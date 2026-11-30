package za.ac.cput.uniworksbackend.factory;



import za.ac.cput.uniworksbackend.domain.Category;
import za.ac.cput.uniworksbackend.util.Helper;

public class CategoryFactory {

    public static Category createCategory(String categoryName,
                                          String description) {


        if (Helper.isNullOrEmpty(categoryName)) {
            return null;
        }

        return new Category.Builder()
                .setCategoryName(categoryName)
                .setDescription(description)
                .build();
    }
}
