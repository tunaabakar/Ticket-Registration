import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class TiketApp extends JFrame {

    private static final String[] KATEGORI = {"VIP", "Festival", "Reguler"};

    private final TiketDAO dao = new TiketDAO();

    private final CardLayout cards = new CardLayout();
    private final JPanel isi = new JPanel(cards);
    private final JLabel lblStatus = new JLabel("Ready"); 

    private final JTextField txtNama = new JTextField(16);
    private final JComboBox<String> cmbKategori = new JComboBox<>(KATEGORI);
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));
    private final JButton btnSave = new JButton("Save Ticket");

    private final DefaultTableModel model =
        new DefaultTableModel(new Object[]{"No", "Name", "Category", "Qty", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable tabel = new JTable(model);
    private final List<Integer> daftarId = new ArrayList<>();   
    private final JButton btnReload = new JButton("Reload");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnHapus = new JButton("Delete");

    public TiketApp() {
        super("MyGO!!!!! Ticket Registration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 680);
        setLocationRelativeTo(null);

        BackgroundPanel latar = new BackgroundPanel("images/background.jpg");
        latar.setLayout(new BorderLayout());

        isi.setOpaque(false);
        isi.add(tengah(buatForm()), "form");
        isi.add(tengah(buatDaftar()), "daftar");

        lblStatus.setOpaque(true);
        lblStatus.setBackground(Color.WHITE);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        latar.add(buatTab(), BorderLayout.NORTH);
        latar.add(isi, BorderLayout.CENTER);
        latar.add(lblStatus, BorderLayout.SOUTH);
        setContentPane(latar);

        btnSave.addActionListener(e -> simpan());
        btnReload.addActionListener(e -> muat());
        btnEdit.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());

        kerjakan("Preparing...", () -> { dao.buatTabel(); return null; },
                 x -> lblStatus.setText("Ready"));
    }


    private JPanel buatTab() {
        JButton tabForm = new JButton("Register");
        JButton tabDaftar = new JButton("Registered List");
        tabForm.addActionListener(e -> cards.show(isi, "form"));
        tabDaftar.addActionListener(e -> { cards.show(isi, "daftar"); muat(); });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        bar.setOpaque(false);
        bar.add(tabForm);
        bar.add(tabDaftar);
        return bar;
    }


    private JPanel tengah(JComponent kartu) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(kartu);
        return p;
    }

    private JPanel buatForm() {
        JLabel judul = new JLabel("Ticket Registration", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setOpaque(false);
        form.add(new JLabel("Name"));        form.add(txtNama);
        form.add(new JLabel("Category"));    form.add(cmbKategori);
        form.add(new JLabel("Qty (max 6)")); form.add(spnJumlah);
        form.add(new JLabel());              form.add(btnSave);

        JPanel kartu = new JPanel(new BorderLayout(0, 16));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));
        kartu.add(judul, BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatDaftar() {
        JLabel judul = new JLabel("Registered Attendees", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnReload);
        tombol.add(btnEdit);
        tombol.add(btnHapus);

        JPanel kartu = new JPanel(new BorderLayout(0, 10));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        kartu.setPreferredSize(new Dimension(580, 340));
        kartu.add(judul, BorderLayout.NORTH);
        kartu.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kartu.add(tombol, BorderLayout.SOUTH);
        return kartu;
    }


    private <T> void kerjakan(String status, Callable<T> db, Consumer<T> ui, JButton... tombol) {
        for (JButton b : tombol) b.setEnabled(false);
        lblStatus.setToolTipText(null);
        lblStatus.setText(status);

        Tugas.jalankan(db,
            hasil -> {
                for (JButton b : tombol) b.setEnabled(true);
                ui.accept(hasil);
            },
            err -> {
                for (JButton b : tombol) b.setEnabled(true);
                lblStatus.setText("Error: " + err);
                lblStatus.setToolTipText(err);
            });
    }


    private void simpan() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name cannot be empty.");
            return;
        }
        String kategori = (String) cmbKategori.getSelectedItem();
        int jumlah = (int) spnJumlah.getValue();

        kerjakan("Saving...", () -> { dao.simpan(nama, kategori, jumlah); return null; },
                 x -> {
                     txtNama.setText("");
                     spnJumlah.setValue(1);
                     lblStatus.setText("Saved! Thank you, " + nama + ".");
                 },
                 btnSave);
    }

    private void muat() {
        kerjakan("Loading...", () -> dao.ambilSemua(),
                 (List<Object[]> data) -> {
                     model.setRowCount(0);
                     daftarId.clear();
                     long pendapatan = 0;
                     int no = data.size();                 
                     for (Object[] r : data) {
                         daftarId.add((int) r[0]);         
                         model.addRow(new Object[]{no--, r[1], r[2], r[3],
                             String.format("Rp %,d", (long) r[4])});
                         pendapatan += (long) r[4];
                     }
                     lblStatus.setText(data.size() + " registered | Total: "
                         + String.format("Rp %,d", pendapatan));
                 },
                 btnReload, btnEdit, btnHapus);
    }

    private void ubah() {
        int baris = barisTerpilih();
        if (baris < 0) return;
        int id = daftarId.get(baris);

        JComboBox<String> kat = new JComboBox<>(KATEGORI);
        kat.setSelectedItem(model.getValueAt(baris, 2));
        JSpinner jml = new JSpinner(
            new SpinnerNumberModel((int) model.getValueAt(baris, 3), 1, 6, 1));
        int ok = JOptionPane.showConfirmDialog(this,
            new Object[]{"Category", kat, "Qty", jml}, "Edit Ticket",
            JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        String kategori = (String) kat.getSelectedItem();
        int jumlah = (int) jml.getValue();
        kerjakan("Updating...", () -> { dao.ubah(id, kategori, jumlah); return null; },
                 x -> muat(), btnReload, btnEdit, btnHapus);
    }

    private void hapus() {
        int baris = barisTerpilih();
        if (baris < 0) return;
        int id = daftarId.get(baris);

        int ok = JOptionPane.showConfirmDialog(this, "Delete this registration?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        kerjakan("Deleting...", () -> { dao.hapus(id); return null; },
                 x -> muat(), btnReload, btnEdit, btnHapus);
    }

    private int barisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) JOptionPane.showMessageDialog(this, "Select a row first.");
        return baris;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TiketApp().setVisible(true));
    }
}
