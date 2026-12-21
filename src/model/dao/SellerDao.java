package model.dao;

import model.entities.Department;
import model.entities.Seller;

import java.util.List;

public interface SellerDao {
    void insert(Seller s);
    void update(Seller d);
    void deleteById(Seller d);
    Seller findById(Integer id);
    List<Seller> findAll();
    List<Seller> findByDepartment(Department d);
}
