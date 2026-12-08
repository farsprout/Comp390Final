package spotifyui;

public class MainApp {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new cardLayout().setVisible(true); // Must say true!
                
            }
        });

    }

}