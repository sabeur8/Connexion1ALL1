package Services;

import Entite.Personne;
import Utlis.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicePersonne implements IService<Personne> {
  private   Connection con2= DataSource.getInstance().getCon();

    @Override
    public boolean ajouter(Personne personne) throws SQLException {
        String sql = "INSERT INTO personne (nom, prenom, age) VALUES (?, ?, ?)";
        try (PreparedStatement pst = con2.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pst.setString(1, personne.getNom());
            pst.setString(2, personne.getPrenom());
            pst.setInt(3, personne.getAge());
            int affected = pst.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = pst.getGeneratedKeys()){
                    if (keys.next()) {
                        personne.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean supprimer(Personne personne) throws SQLException {
        if (personne.getId() <= 0) {
            return false; // require a valid id to delete
        }
        String sql = "DELETE FROM personne WHERE id = ?";
        try (PreparedStatement pst = con2.prepareStatement(sql)){
            pst.setInt(1, personne.getId());
            int affected = pst.executeUpdate();
            return affected > 0;
        }
    }

    @Override
    public boolean modifier(Personne personne) throws SQLException {
        if (personne.getId() <= 0) {
            return false; // require existing id to update
        }
        String sql = "UPDATE personne SET nom = ?, prenom = ?, age = ? WHERE id = ?";
        try (PreparedStatement pst = con2.prepareStatement(sql)){
            pst.setString(1, personne.getNom());
            pst.setString(2, personne.getPrenom());
            pst.setInt(3, personne.getAge());
            pst.setInt(4, personne.getId());
            int affected = pst.executeUpdate();
            return affected > 0;
        }
    }

    @Override
    public List<Personne> afficher() throws SQLException {
        List<Personne> list = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, age FROM personne";
        try (Statement stmt = con2.createStatement(); ResultSet rs = stmt.executeQuery(sql)){
            while (rs.next()){
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                int age = rs.getInt("age");
                Personne p = new Personne(id, nom, prenom, age);
                list.add(p);
            }
        }
        return list;
    }

    @Override
    public Personne findById(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom, age FROM personne WHERE id = ?";
        try (PreparedStatement pst = con2.prepareStatement(sql)){
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()){
                if (rs.next()){
                    return new Personne(rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"), rs.getInt("age"));
                }
            }
        }
        return null;
    }
}
