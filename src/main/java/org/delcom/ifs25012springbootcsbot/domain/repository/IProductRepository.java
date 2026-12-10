package org.delcom.ifs25012springbootcsbot.domain.repository;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;

public interface IProductRepository extends IRepository<Product, Integer> {
    boolean existsByName(String name);
}
