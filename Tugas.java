import javax.swing.SwingUtilities;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class Tugas {

    public static <T> void jalankan(Callable<T> tugasDb,
                                    Consumer<T> tugasUi,
                                    Consumer<String> tugasError) {
        new Thread(() -> {
            try {
                T hasil = tugasDb.call();                          
                SwingUtilities.invokeLater(() -> tugasUi.accept(hasil));
            } catch (Exception ex) {
                String pesan = ex.getMessage();
                SwingUtilities.invokeLater(() -> tugasError.accept(pesan));
            }
        }).start();
    }
}
