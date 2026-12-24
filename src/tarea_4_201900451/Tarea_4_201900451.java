/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package tarea_4_201900451;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 *
 * @author kevin.oliva
 */
public class Tarea_4_201900451 extends JFrame implements ActionListener{

    public static final int meta_pos_x = 820;
    public static final int salida_pos_x = 20;
    public static final int img_ancho = 70;
    public static final int img_altura = 60;

    public JPanel pista;
    public JLabel[] corredores;
    public JLabel result;
    public JButton btnIniciar;
    public volatile boolean ganador;

    public String[] nombre;
    public String[] docs;

    public Tarea_4_201900451(){
        setTitle("Carrera de Participantes - IPC1");
        setSize(960, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        corredores = new JLabel[5];
        nombre = new String[]{"Corredor 1", "Corredor 2", "Corredor 3", "Corredor 4", "Corredor 5"};
        docs = new String[]{"img1.jpg", "img2.jpg", "img3.jpg", "img4.jpg", "img5.jpg"};
        ganador = false;

        verUi();
    }//fin del constructor

    public void verUi(){
        setLayout(new BorderLayout());

        pista = new JPanel(null){
            @Override
            protected void paintComponent(Graphics graficos){
                super.paintComponent(graficos);
                Color[] colores ={
                    new Color(220, 240, 220), new Color(240, 255, 240),
                    new Color(220, 240, 220), new Color(240, 255, 240),
                    new Color(220, 240, 220)
                };
                for(int i = 0; i < 5; i++){
                    graficos.setColor(colores[i]);
                    graficos.fillRect(0, i * 80, getWidth(), 80);
                    graficos.setColor(Color.LIGHT_GRAY);
                    graficos.drawLine(0, (i + 1) * 80, getWidth(), (i + 1) * 80);
                }//fin del for
                graficos.setColor(new Color(0, 150, 0));
                graficos.fillRect(salida_pos_x + img_ancho, 0, 4, getHeight());
                graficos.setColor(Color.WHITE);
                graficos.setFont(new Font("Arial", Font.BOLD, 11));
                graficos.drawString("SALIDA", salida_pos_x + 2, 14);
                graficos.setColor(Color.RED);
                graficos.fillRect(meta_pos_x, 0, 4, getHeight());
                graficos.setColor(Color.WHITE);
                graficos.drawString("META", meta_pos_x + 6, 14);
            }//fin del metodo paintComponent
        };
        pista.setBackground(Color.WHITE);

        for(int i = 0; i < 5; i++){
            ImageIcon imagen = verImg(docs[i]);
            corredores[i] = new JLabel(imagen);
            corredores[i].setBounds(salida_pos_x, 10 + i * 80, img_ancho, img_altura);
            pista.add(corredores[i]);
        }//fin del for

        result = new JLabel("", SwingConstants.CENTER);
        result.setFont(new Font("Arial", Font.BOLD, 16));
        result.setForeground(new Color(180, 0, 0));
        result.setBounds(0, 410, 960, 30);
        pista.add(result);

        add(pista, BorderLayout.CENTER);

        JPanel btn = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        btn.setBackground(new Color(50, 50, 50));
        btnIniciar = new JButton("Iniciar carrera");
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 14));
        btnIniciar.setBackground(new Color(0, 120, 0));
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFocusPainted(false);
        btnIniciar.addActionListener(this);
        btn.add(btnIniciar);
        add(btn, BorderLayout.SOUTH);
    }//fin del metodo verUi

    @Override
    public void actionPerformed(ActionEvent e){
        if(e.getSource() == btnIniciar){
            iniciar();
        }//fin del if
    }//fin del metodo actionPerformed

    public ImageIcon verImg(String arch){
        try{
            ImageIcon original = new ImageIcon(getClass().getResource("/imagenes/" + arch));
            if(original.getIconWidth() <= 0){
                throw new Exception("imagen no encontrada");
            }//fin del if
            return original;
        } catch(Exception e){
            BufferedImage img = new BufferedImage(img_ancho, img_altura, BufferedImage.TYPE_INT_RGB);
            Graphics2D lienzo = img.createGraphics();
            lienzo.setColor(new Color(100, 149, 237));
            lienzo.fillRoundRect(0, 0, img_ancho, img_altura, 15, 15);
            lienzo.dispose();
            return new ImageIcon(img);
        }//fin del try-catch
    }//fin del metodo verImg

    public void iniciar(){
        btnIniciar.setEnabled(false);
        ganador = false;
        result.setText("");

        for(int i = 0; i < 5; i++){
            corredores[i].setLocation(salida_pos_x, 10 + i * 80);
        }//fin del for
        pista.repaint();

        Random rand = new Random();
        for(int i = 0; i < 5; i++){
            int pausa = 15 + rand.nextInt(35);
            hilo1 hil = new hilo1(i, pausa, this);
            hil.start();
        }//fin del for
    }//fin del metodo iniciar

    public static void main(String[] args){
        Tarea_4_201900451 interfaz = new Tarea_4_201900451();
        interfaz.setVisible(true);
    }//fin del main

}//fin de la clase Tarea_4_201900451

class hilo1 extends Thread{

    public int id_corredor;
    public int pausa;
    public Tarea_4_201900451 interfaz;

    public hilo1(int id_corredor, int pausa, Tarea_4_201900451 interfaz){
        this.id_corredor = id_corredor;
        this.pausa = pausa;
        this.interfaz = interfaz;
    }//fin del constructor

    @Override
    public void run(){
        while(true){
            int x = interfaz.corredores[id_corredor].getX();

            if(x + Tarea_4_201900451.img_ancho >= Tarea_4_201900451.meta_pos_x){
                if(!interfaz.ganador){
                    interfaz.ganador = true;
                    final String nom = interfaz.nombre[id_corredor];
                    SwingUtilities.invokeLater(new Runnable(){
                        public void run(){
                            interfaz.result.setText("GANADOR: " + nom);
                            interfaz.btnIniciar.setEnabled(true);
                            JOptionPane.showMessageDialog(interfaz,
                                nom + " gano",
                                "Tenemos ganador",
                                JOptionPane.INFORMATION_MESSAGE);
                        }//fin del run
                    });
                }//fin del if ganador
                break;
            }//fin del if meta

            final int nuvo = x + 4;
            SwingUtilities.invokeLater(new Runnable(){
                public void run(){
                    interfaz.corredores[id_corredor].setLocation(nuvo, interfaz.corredores[id_corredor].getY());
                }//fin del run
            });

            try{
                Thread.sleep(pausa);
            } catch(InterruptedException e){
                break;
            }//fin del try-catch

        }//fin del while
    }//fin del metodo run

}//fin de la clase hilo1
