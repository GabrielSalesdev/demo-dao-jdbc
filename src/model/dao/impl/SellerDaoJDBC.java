package model.dao.impl;

import db.DB;
import db.DbException;
import model.dao.SellerDao;
import model.entities.Department;
import model.entities.Seller;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SellerDaoJDBC implements SellerDao {
    //Armazena uma conexão com o bd
    private Connection conn;

    //Construtores, o segundo recebe a conexão com bd
    public SellerDaoJDBC() {}
    public SellerDaoJDBC(Connection conn) {
        this.conn = conn;
    }

    //Um Vendedor possui -- Id || Nome || Email || Data de nascimento || Sálario base || !Departamento!

    @Override
    //Insere um vendedor no banco e recupera ser ID gerado automaticamente
    public void insert(Seller s) {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement "INSERT INTO seller (Name, Email, BirthDate, BaseSalary, DepartmentId) " +
                            "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);

            st.setString(1, s.getName());
            st.setString(2, s.getEmail());
            st.setDate(3, new java.sql.Date(s.getBirthDate().getTime()));
            st.setDouble(4, s.getBaseSalary());
            st.setInt(5, s.getDepartment().getId());

            // Verifica se o cadastro do vendedor foi realizado e recupera o ID gerado pelo banco
            int row = st.executeUpdate();
            if (row > 0) {
                ResultSet rs = st.getGeneratedKeys();

                if (rs.next()) {
                    int id = rs.getInt(1);
                    s.setId(id);
                }
                DB.closeResultSet(rs);
            } else {
                throw new DbException("Unexpected error! No rows affected!");
            }
        }
        catch (SQLException e) {
            throw new DbException(e.getMessage());
        }
        finally {
            DB.closeStatement(st);
        }
    }

    @Override
    // Atualiza os dados de um vendedor com base no seu id
    public void update(Seller s) {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement("UPDATE seller SET Name = ?, Email = ?, BirthDate = ?, BaseSalary = ?, " +
                            "DepartmentId = ? WHERE Id = ?");

            st.setString(1, s.getName());
            st.setString(2, s.getEmail());
            st.setDate(3, new java.sql.Date(s.getBirthDate().getTime()));
            st.setDouble(4, s.getBaseSalary());
            st.setInt(5, s.getDepartment().getId());
            st.setInt(6, s.getId());
            st.executeUpdate();
        }
        catch (SQLException e) {
            throw new DbException(e.getMessage());
        }
        finally {
            DB.closeStatement(st);
        }
    }

    @Override
    //Deleta um vendedor do banco com base no seu id
    public void deleteById(Integer id) {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement("DELETE FROM seller WHERE Id = ?");
            st.setInt(1, id);
            st.executeUpdate();
        }
        catch (SQLException e) {
            throw new DbException(e.getMessage());
        }
        finally {
            DB.closeStatement(st);
        }
    }

    @Override
    // Busca un vendedor pelo ID, incluindo os dados do seu departamento
    public Seller findById(Integer id) {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement("SELECT seller.*, department.Name as DepName FROM seller INNER JOIN department " +
                            "ON seller.DepartmentId = department.Id WHERE seller.Id = ?");

            st.setInt(1, id);
            rs = st.executeQuery();

            if (rs.next()) {
                Department d = instantiateDepartment(rs);
                Seller s = instantiateSeller(rs, d);
                return s;
            }
            return null;
        }
        catch (SQLException e) {
            throw new DbException(e.getMessage());
        }
        finally {
            DB.closeResultSet(rs);
            DB.closeStatement(st);
        }
    }

    @Override
    // Retorna todos os vendedores cadastrados (Em ordem alfabetica)
    public List<Seller> findAll() {
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = conn.prepareStatement(
                    "SELECT seller.*, department.Name as DepName FROM seller INNER JOIN department " +
                    "ON seller.DepartmentId = department.Id ORDER BY seller.Name");

            rs = ps.executeQuery();
            List<Seller> list = new ArrayList<>();
            Map<Integer, Department> map = new HashMap<>();

            while (rs.next()) {
                Department dep = map.get(rs.getInt("DepartmentId"));

                if (dep == null) {
                    dep = instantiateDepartment(rs);
                    map.put(rs.getInt("DepartmentId"), dep);
                }

                Seller s = instantiateSeller(rs, dep);
                list.add(s);
            }
            return list;
        }
        catch (SQLException e) {
            throw new DbException(e.getMessage());
        }
        finally {
            DB.closeResultSet(rs);
            DB.closeStatement(ps);
        }
    }

    @Override
    // Busca todos os vendedores de um departamento específico, organizados pelo nome.
    public List<Seller> findByDepartment(Department d) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = conn.prepareStatement(
                    "SELECT seller.*, department.Name as DepName FROM seller INNER JOIN department " +
                            "ON seller.DepartmentId = department.Id " +
                            "WHERE seller.DepartmentId = ? " +
                            "ORDER BY seller.Name");

            ps.setInt(1, d.getId());
            rs = ps.executeQuery();

            List<Seller> list = new ArrayList<>();
            Map<Integer, Department> map = new HashMap<>();

            while (rs.next()) {
                Department dep = map.get(rs.getInt("DepartmentId"));

                if (dep == null) {
                    dep = instantiateDepartment(rs);
                    map.put(rs.getInt("DepartmentId"), dep);
                }

                Seller s = instantiateSeller(rs, dep);
                list.add(s);
            }

            return list;
        }
        catch (SQLException e) {
            throw new DbException(e.getMessage());
        }
        finally {
            DB.closeResultSet(rs);
            DB.closeStatement(ps);
        }
    }
    //Cria um objeto Seller preenchendo seus atributos com os dados do ResultSet.
    private Seller instantiateSeller(ResultSet rs, Department d) throws SQLException {
        Seller s = new Seller();
        s.setId(rs.getInt("Id"));
        s.setName(rs.getString("Name"));
        s.setEmail(rs.getString("Email"));
        s.setBaseSalary(rs.getDouble("BaseSalary"));
        s.setBirthDate(rs.getDate("BirthDate"));
        s.setDepartment(d);
        return s;
    }
    // Cria um objeto Department preenchendo seus atributos com os dados do ResultSet.
    private Department instantiateDepartment(ResultSet rs) throws SQLException {
        Department dep = new Department();
        dep.setId(rs.getInt("DepartmentId"));
        dep.setName(rs.getString("DepName"));
        return dep;
    }
}
