import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Random;

public class OyunPaneli extends JPanel implements ActionListener {

    private final int EKRAN_GENISLIK = 600;
    private final int EKRAN_YUKSEKLIK = 600;
    private final int KUTU_BOYUTU = 25;
    private final int TOPLAM_KUTU = (EKRAN_GENISLIK * EKRAN_YUKSEKLIK) / (KUTU_BOYUTU * KUTU_BOYUTU);

    private final int[] x = new int[TOPLAM_KUTU];
    private final int[] y = new int[TOPLAM_KUTU];
    private int yilanUzunlugu = 3;

    private int yemX;
    private int yemY;
    private int yenilenYem = 0;

    private char yon = 'R';
    private boolean calisiyor = false;
    private Timer zamanlayici;
    private Random rastgele;
    
    private Image kafaResmi;

    public OyunPaneli() {
        rastgele = new Random();
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new KlavyeKontrolu());

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });

        try {
            kafaResmi = new ImageIcon("resim.jpg.jpg").getImage();
        } catch (Exception e) {
            kafaResmi = null;
        }

        oyunuBaslat();
    }

    public void sesCal(String dosyaAdi) {
        try {
            File sesDosyasi = new File(dosyaAdi);
            if (sesDosyasi.exists()) {
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(sesDosyasi);
                Clip clip = AudioSystem.getClip();
                clip.open(audioInput);
                clip.start();
            }
        } catch (Exception e) {
            System.out.println("Ses hatasi: " + e.getMessage());
        }
    }

    public void oyunuBaslat() {
        yilanUzunlugu = 3;
        yenilenYem = 0;
        yon = 'R';
        
        for (int i = 0; i < yilanUzunlugu; i++) {
            x[i] = 100 - (i * KUTU_BOYUTU);
            y[i] = 100;
        }

        yemOlustur();
        calisiyor = true;
        
        if (zamanlayici != null) {
            zamanlayici.stop();
        }
        zamanlayici = new Timer(100, this);
        zamanlayici.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Arka Plan Resmi
        if (kafaResmi != null) {
            g.drawImage(kafaResmi, 0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK, this);
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, EKRAN_GENISLIK, EKRAN_YUKSEKLIK);
        }

        if (calisiyor) {
            // Yem
            g.setColor(Color.RED);
            g.fillRect(yemX, yemY, KUTU_BOYUTU, KUTU_BOYUTU);

            // Yılanın Tüm Parçaları Fotoğraftan Oluşuyor
            for (int i = 0; i < yilanUzunlugu; i++) {
                if (kafaResmi != null) {
                    g.drawImage(kafaResmi, x[i], y[i], KUTU_BOYUTU, KUTU_BOYUTU, this);
                } else {
                    g.setColor(new Color(0, 200, 0));
                    g.fillRect(x[i], y[i], KUTU_BOYUTU, KUTU_BOYUTU);
                }
            }

            // Skor
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("Skor: " + yenilenYem, 10, 25);

        } else {
            oyunBitti(g);
        }
    }

    public void yemOlustur() {
        yemX = rastgele.nextInt((int) (EKRAN_GENISLIK / KUTU_BOYUTU)) * KUTU_BOYUTU;
        yemY = rastgele.nextInt((int) (EKRAN_YUKSEKLIK / KUTU_BOYUTU)) * KUTU_BOYUTU;
    }

    public void hareketEt() {
        for (int i = yilanUzunlugu; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (yon) {
            case 'U': y[0] -= KUTU_BOYUTU; break;
            case 'D': y[0] += KUTU_BOYUTU; break;
            case 'L': x[0] -= KUTU_BOYUTU; break;
            case 'R': x[0] += KUTU_BOYUTU; break;
        }
    }

    public void yemKontrol() {
        if ((x[0] == yemX) && (y[0] == yemY)) {
            yilanUzunlugu++;
            yenilenYem++;
            sesCal("olum.wav");
            yemOlustur();
        }
    }

    public void carpismaKontrol() {
        for (int i = yilanUzunlugu; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                calisiyor = false;
            }
        }

        if (x[0] < 0 || x[0] >= EKRAN_GENISLIK || y[0] < 0 || y[0] >= EKRAN_YUKSEKLIK) {
            calisiyor = false;
        }

        if (!calisiyor) {
            zamanlayici.stop();
            sesCal("olum.wav");
        }
    }

    public void oyunBitti(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Skorun: " + yenilenYem, 240, 240);

        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("OYUN BİTTİ!", 150, 310);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.drawString("Yeniden Başlamak İçin SPACE Tuşuna Bas", 100, 370);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (calisiyor) {
            hareketEt();
            yemKontrol();
            carpismaKontrol();
        }
        repaint();
    }

    private class KlavyeKontrolu extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int tus = e.getKeyCode();

            if (!calisiyor && tus == KeyEvent.VK_SPACE) {
                oyunuBaslat();
                repaint();
                return;
            }

            if ((tus == KeyEvent.VK_LEFT || tus == KeyEvent.VK_A) && yon != 'R') {
                yon = 'L';
            }
            if ((tus == KeyEvent.VK_RIGHT || tus == KeyEvent.VK_D) && yon != 'L') {
                yon = 'R';
            }
            if ((tus == KeyEvent.VK_UP || tus == KeyEvent.VK_W) && yon != 'D') {
                yon = 'U';
            }
            if ((tus == KeyEvent.VK_DOWN || tus == KeyEvent.VK_S) && yon != 'U') {
                yon = 'D';
            }
        }
    }
}