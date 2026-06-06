package com.bookstore.core.models;

import java.util.List;
public interface ProductDetails {
    String getProductTitle();
    String getDescription();
    String getCategory();
    String getProductStatus();
    List<ProductItems> getProductMulti();
}
