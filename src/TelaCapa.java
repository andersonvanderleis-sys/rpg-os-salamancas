import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class TelaCapa extends JFrame {

    private static TelaCapa janela;
    private static final Object lock = new Object();

    public TelaCapa() {
        setTitle("GUERRA DE TERRITÓRIOS: ALBUQUERQUE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);

        setContentPane(new JPanel() {
            Image imagemFundo;
            {
                try {
                    File pastaRaiz = new File(".");
                    File[] arquivos = pastaRaiz.listFiles();
                    File arquivoCapa = null;

                    if (arquivos != null) {
                        for (File f : arquivos) {
                            if (f.isFile() && f.getName().toLowerCase().startsWith("capa")) {
                                arquivoCapa = f;
                                break;
                            }
                        }
                    }

                    if (arquivoCapa != null) {
                        imagemFundo = ImageIO.read(arquivoCapa);
                    } else {
                        System.out.println("⚠️ Nenhum arquivo começando com 'capa' foi encontrado em: " + pastaRaiz.getAbsolutePath());
                    }
                } catch (IOException e) {
                    System.out.println("⚠️ ERRO ao ler o arquivo da capa!");
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (imagemFundo != null) {
                    g.drawImage(imagemFundo, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(Color.BLACK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(Color.WHITE);
                    g.drawString("ERRO: capa.jpg não encontrada!", getWidth()/2 - 100, getHeight()/2);
                }
            }
        });

        setLayout(null);

        JButton btnIniciar = new JButton("ENTRAR EM ALBUQUERQUE");
        btnIniciar.setFont(new Font("Impact", Font.PLAIN, 28));
        btnIniciar.setBackground(new Color(0, 100, 80));
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFocusPainted(false);
        btnIniciar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 165, 32), 2),
                BorderFactory.createEmptyBorder(10, 30, 10, 30)
        ));
        btnIniciar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnIniciar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnIniciar.setBackground(new Color(0, 140, 110));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnIniciar.setBackground(new Color(0, 100, 80));
            }
        });

        btnIniciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fecharJanela();
            }
        });

        add(btnIniciar);

        // Permite iniciar com ENTER e fechar com ESC
        getRootPane().setDefaultButton(btnIniciar);
        getRootPane().registerKeyboardAction(
                e -> System.exit(0),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int larguraBotao = 360;
                int alturaBotao = 68;
                int x = (getWidth() - larguraBotao) / 2;
                int y = (int) (getHeight() * 0.833);
                btnIniciar.setBounds(x, y, larguraBotao, alturaBotao);
            }
        });
    }

    private void fecharJanela() {
        this.dispose();
        synchronized (lock) {
            lock.notifyAll();
        }
    }

    public static void mostrarJanela() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                janela = new TelaCapa();
                janela.setVisible(true);
            }
        });

        synchronized (lock) {
            try {
                lock.wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}