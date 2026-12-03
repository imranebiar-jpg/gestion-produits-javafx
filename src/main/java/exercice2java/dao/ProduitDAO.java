package exercice2java.dao;

import exercice2java.model.Produit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    public void initTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS produits (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nom VARCHAR(100) NOT NULL,
                    categorie VARCHAR(100) NOT NULL,
                    prix DOUBLE NOT NULL,
                    quantite INT NOT NULL
                )
                """;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void saveAll(List<Produit> produits) throws SQLException {
        initTable();
        String sql = "INSERT INTO produits (nom, categorie, prix, quantite) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Produit p : produits) {
                ps.setString(1, p.getNom());
                ps.setString(2, p.getCategorie());
                ps.setDouble(3, p.getPrix());
                ps.setInt(4, p.getQuantite());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<Produit> findAll() throws SQLException {
        initTable();
        List<Produit> list = new ArrayList<>();
        String sql = "SELECT id, nom, categorie, prix, quantite FROM produits ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Produit p = new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("categorie"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite")
                );
                list.add(p);
            }
        }
        return list;
    }
}
