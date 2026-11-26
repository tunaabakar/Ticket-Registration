import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TiketDAO {

    private static final String URL =
        "jdbc:mysql://localhost:3306/mygo_db"
        + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static long harga(String kategori) {
        switch (kategori) {
            case "VIP":      return 1_500_000;
            case "Festival": return   900_000;
            default:         return   500_000;
        }
    }


    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void buatTabel() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tiket ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "nama VARCHAR(50) NOT NULL,"
                + "kategori VARCHAR(20) NOT NULL,"
                + "jumlah INT NOT NULL,"
                + "total BIGINT NOT NULL)");
        }
    }

    private void tulis(String sql, Object... param) throws SQLException {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);                      
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (int i = 0; i < param.length; i++) ps.setObject(i + 1, param[i]);
                ps.executeUpdate();
                c.commit();                               
            } catch (SQLException e) {
                c.rollback();                             
                throw e;
            }
        }
    }

    public void simpan(String nama, String kategori, int jumlah) throws SQLException {
        tulis("INSERT INTO tiket (nama, kategori, jumlah, total) VALUES (?, ?, ?, ?)",
              nama, kategori, jumlah, harga(kategori) * jumlah);
    }

    public void ubah(int id, String kategori, int jumlah) throws SQLException {
        tulis("UPDATE tiket SET kategori = ?, jumlah = ?, total = ? WHERE id = ?",
              kategori, jumlah, harga(kategori) * jumlah, id);
    }

    public void hapus(int id) throws SQLException {
        tulis("DELETE FROM tiket WHERE id = ?", id);
        resetCounter();
    }

    private void resetCounter() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("ALTER TABLE tiket AUTO_INCREMENT = 1");
        }
    }


    public List<Object[]> ambilSemua() throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        String sql = "SELECT id, nama, kategori, jumlah, total FROM tiket ORDER BY id DESC";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Object[]{
                    rs.getInt("id"), rs.getString("nama"), rs.getString("kategori"),
                    rs.getInt("jumlah"), rs.getLong("total")});
            }
        }
        return hasil;
    }
}
