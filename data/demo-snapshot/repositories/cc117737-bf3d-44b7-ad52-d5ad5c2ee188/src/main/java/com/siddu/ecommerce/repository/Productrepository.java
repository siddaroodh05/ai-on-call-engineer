package com.siddu.ecommerce.repository;

import com.siddu.ecommerce.Entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Productrepository extends JpaRepository<Product,Integer> {

    @Query(value = "SELECT * FROM unknown_table", nativeQuery = true)
    List<Object[]> simulateDatabaseError();

}
