package com.bookstore.core.service;

import com.bookstore.core.models.GenericCF;

public interface GraphQLService {

    GenericCF getContentFragment(String cfPath);
}