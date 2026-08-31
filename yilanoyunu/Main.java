import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame pencere = new JFrame("Yılan Oyunu");
        
        pencere.add(new OyunPaneli());
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.setSize(620, 640); // Pencere boyutunu doğrudan 600x600 paneline göre sabitledik
        pencere.setResizable(false);
        pencere.setLocationRelativeTo(null);
        pencere.setVisible(true);
    }
}