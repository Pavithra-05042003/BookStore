package com.bookstore.core.models;

import java.util.Date;

public interface ProductItems {

    String getPrdTitle();
    Date getExpiryDate();
    String prdPrice();
    String getImgPath();
    String getColor();
    String getTag();
}

