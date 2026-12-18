package model.dao;

import model.entities.Department;

import java.util.List;

public interface DepartmentDao {
    void insert(Department d);
    void update(Department d);
    void deleteById(Department d);
    Department findById(Integer id);
    List<Department> findAll();
}
