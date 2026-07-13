package hermes;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class PanelGrafo2D extends JPanel {

    private Grafo         grafo;
    private List<Integer> ruta;
    private int           nodoOrigen  = -1;
    private int           nodoDestino = -1;

    private static final Color[] COLORES_ZONA = {
        new Color(0x378ADD),  // ENTRADA
        new Color(0xE53935),  // EMERGENCIAS
        new Color(0x8E24AA),  // CIRUGIA
        new Color(0xF4511E),  // UCI
        new Color(0x1D9E75),  // FARMACIA
        new Color(0x039BE5),  // RADIOLOGIA
        new Color(0xFB8C00),  // PEDIATRIA
        new Color(0xE91E63),  // CARDIOLOGIA
        new Color(0x43A047),  // LABORATORIO
        new Color(0x6D4C41),  // ADMINISTRACION
        new Color(0x888780),  // ASCENSOR
        new Color(0xB4B2A9),  // PASILLO
        new Color(0xEF9F27),  // PUENTE
        new Color(0x20C8E0),  // HELIPUERTO
        new Color(0x2ECC71),  // JARDIN
        new Color(0xE67E22),  // CAFETERIA
    };

    public PanelGrafo2D(Grafo grafo) {
        this.grafo = grafo;
        setBackground(new Color(0x0D0D1A));
        setPreferredSize(new Dimension(300, 600));
    }

    public void setRuta(List<Integer> ruta, int origen, int destino) {
        this.ruta        = ruta;
        this.nodoOrigen  = origen;
        this.nodoDestino = destino;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // ── Título ────────────────────────────────────────────────────────────
        g.setColor(new Color(0xEF9F27));
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("GRAFO DEL HOSPITAL", 14, 22);
        g.setColor(new Color(0x555570));
        g.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g.drawString("Dijkstra — ruta óptima", 14, 34);

        if (grafo == null) return;

        List<Nodo> nodos = grafo.getNodos();
        int n = nodos.size();

        // ── Layout: dividimos el ancho en 3 columnas por edificio ────────────
        // Columna 0 = URGENCIAS  (x ~ 50)
        // Columna 1 = PRINCIPAL  (x ~ 150)
        // Columna 2 = LABS+EXT   (x ~ 250)
        // Dentro de cada columna, la Y depende del piso

        int[] px = new int[n];
        int[] py = new int[n];

        // Contar nodos por (edificio, piso) para distribuir horizontalmente
        int[] cntURG  = new int[6];
        int[] cntPPAL = new int[6];
        int[] cntLAB  = new int[6];
        int[] cntEXT  = new int[6];
        for (Nodo nd : nodos) {
            int p = Math.min(nd.piso, 5);
            switch (nd.edificio) {
                case "URGENCIAS":    cntURG[p]++;  break;
                case "LABORATORIOS": cntLAB[p]++;  break;
                case "EXTERIOR":     cntEXT[p]++;  break;
                default:             cntPPAL[p]++; break;
            }
        }

        int[] idxURG  = new int[6];
        int[] idxPPAL = new int[6];
        int[] idxLAB  = new int[6];
        int[] idxEXT  = new int[6];

        int margenTop  = 44;
        int margenBot  = 110; // espacio para leyenda de ruta abajo
        int areaH      = h - margenTop - margenBot;
        int maxPiso    = 5;   // pisos 0-5

        // Centros de columna
        int colURG  = (int)(w * 0.13f);
        int colPPAL = (int)(w * 0.47f);
        int colLAB  = (int)(w * 0.82f);

        for (int i = 0; i < n; i++) {
            Nodo nd = nodos.get(i);
            int p   = Math.min(nd.piso, 5);
            // Y: piso 0 abajo, piso 5 arriba
            int yBase = margenTop + (int)((maxPiso - p) / (float)maxPiso * areaH);

            switch (nd.edificio) {
                case "URGENCIAS": {
                    int tot = cntURG[p], idx = idxURG[p]++;
                    int spread = (tot > 1) ? 18 * (tot - 1) : 0;
                    px[i] = colURG - spread/2 + idx * 18;
                    py[i] = yBase;
                    break;
                }
                case "LABORATORIOS": {
                    int tot = cntLAB[p], idx = idxLAB[p]++;
                    int spread = (tot > 1) ? 18 * (tot - 1) : 0;
                    px[i] = colLAB - spread/2 + idx * 18;
                    py[i] = yBase;
                    break;
                }
                case "EXTERIOR": {
                    int tot = cntEXT[p], idx = idxEXT[p]++;
                    px[i] = colPPAL - 10 + idx * 20;
                    py[i] = yBase + 18;
                    break;
                }
                default: { // PRINCIPAL
                    int tot = cntPPAL[p], idx = idxPPAL[p]++;
                    int spread = (tot > 1) ? 22 * (tot - 1) : 0;
                    px[i] = colPPAL - spread/2 + idx * 22;
                    py[i] = yBase;
                    break;
                }
            }
        }

        // ── Líneas horizontales de piso + etiquetas ───────────────────────────
        g.setFont(new Font("SansSerif", Font.BOLD, 8));
        for (int p = 0; p <= maxPiso; p++) {
            int yp = margenTop + (int)((maxPiso - p) / (float)maxPiso * areaH);
            g.setColor(new Color(0x1E1E35));
            g.drawLine(6, yp, w - 6, yp);
            g.setColor(new Color(0x3A3A5A));
            g.drawString("P" + p, 2, yp + 3);
        }

        // Separadores verticales entre edificios
        g.setColor(new Color(0x1E1E35));
        g.drawLine((colURG + colPPAL) / 2, margenTop, (colURG + colPPAL) / 2, h - margenBot);
        g.drawLine((colPPAL + colLAB) / 2, margenTop, (colPPAL + colLAB) / 2, h - margenBot);

        // Etiquetas de edificio arriba
        g.setFont(new Font("SansSerif", Font.BOLD, 8));
        g.setColor(new Color(0xE53935));
        g.drawString("URG", colURG - 10, margenTop - 4);
        g.setColor(new Color(0x378ADD));
        g.drawString("PPAL", colPPAL - 12, margenTop - 4);
        g.setColor(new Color(0x43A047));
        g.drawString("LABS", colLAB - 10, margenTop - 4);

        // ── Aristas ───────────────────────────────────────────────────────────
        for (int i = 0; i < n; i++) {
            for (Grafo.Arista a : grafo.getVecinos(i)) {
                if (a.destino <= i) continue;
                boolean enR = enRuta(i, a.destino);

                if (a.esAscensor) {
                    g.setColor(enR ? new Color(0xEF9F27) : new Color(0x4A42B0));
                    g.setStroke(new BasicStroke(enR ? 2.2f : 1f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{4, 3}, 0));
                } else if (a.esPuente) {
                    g.setColor(enR ? new Color(0xEF9F27) : new Color(0x7A6010));
                    g.setStroke(new BasicStroke(enR ? 2.5f : 1.2f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{6, 3}, 0));
                } else {
                    g.setColor(enR ? new Color(0xEF9F27) : new Color(0x2E2E50));
                    g.setStroke(new BasicStroke(enR ? 2.2f : 1f));
                }
                g.drawLine(px[i], py[i], px[a.destino], py[a.destino]);

                // Peso solo en aristas de ruta
                if (enR) {
                    int mx = (px[i] + px[a.destino]) / 2;
                    int my = (py[i] + py[a.destino]) / 2;
                    g.setColor(new Color(0xEF9F27));
                    g.setFont(new Font("SansSerif", Font.BOLD, 7));
                    g.drawString(String.format("%.0fm", a.peso), mx + 2, my - 2);
                }
            }
        }
        g.setStroke(new BasicStroke(1f));

        // ── Nodos como cuadrados de colores ───────────────────────────────────
        int sq = 11; // mitad del lado del cuadrado
        for (int i = 0; i < n; i++) {
            Nodo nd     = nodos.get(i);
            int  ord    = Math.min(nd.tipo.ordinal(), COLORES_ZONA.length - 1);
            Color color = COLORES_ZONA[ord];

            boolean esOrigen  = (i == nodoOrigen);
            boolean esDestino = (i == nodoDestino);
            boolean enRuta    = ruta != null && ruta.contains(i);

            // Halo para nodos en ruta
            if (enRuta) {
                g.setColor(new Color(0xEF9F27, false));
                g.fillRect(px[i] - sq - 3, py[i] - sq - 3, (sq + 3)*2, (sq + 3)*2);
            }

            // Cuadrado relleno
            Color fill = esOrigen  ? new Color(0x1D9E75)
                       : esDestino ? new Color(0xE53935)
                       : color;
            g.setColor(fill);
            g.fillRect(px[i] - sq, py[i] - sq, sq*2, sq*2);

            // Borde
            g.setColor(enRuta ? new Color(0xFFCC33) : new Color(0xFFFFFF, false).darker());
            g.setStroke(new BasicStroke(enRuta ? 1.8f : 0.8f));
            g.drawRect(px[i] - sq, py[i] - sq, sq*2, sq*2);
            g.setStroke(new BasicStroke(1f));

            // ID dentro del cuadrado
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 7));
            FontMetrics fm = g.getFontMetrics();
            String idStr = String.valueOf(i);
            g.drawString(idStr, px[i] - fm.stringWidth(idStr)/2, py[i] + 3);

            // Nombre abreviado debajo
            g.setColor(enRuta ? new Color(0xEF9F27) : new Color(0x888780));
            g.setFont(new Font("SansSerif", Font.PLAIN, 7));
            String lbl = nd.nombre.length() > 8 ? nd.nombre.substring(0, 7) + "." : nd.nombre;
            FontMetrics fm2 = g.getFontMetrics();
            g.drawString(lbl, px[i] - fm2.stringWidth(lbl)/2, py[i] + sq + 9);
        }

        // ── Panel de ruta óptima abajo ────────────────────────────────────────
        int yPanel = h - margenBot + 6;
        g.setColor(new Color(0x12122A));
        g.fillRect(0, yPanel, w, margenBot);
        g.setColor(new Color(0x2A2A4A));
        g.drawLine(0, yPanel, w, yPanel);

        if (ruta != null && !ruta.isEmpty()) {
            g.setColor(new Color(0xEF9F27));
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.drawString("► Ruta óptima encontrada", 10, yPanel + 14);

            g.setColor(new Color(0x555570));
            g.setFont(new Font("SansSerif", Font.PLAIN, 8));
            g.drawString(ruta.size() + " nodos", 10, yPanel + 25);

            // Dibujar cadena de nodos de la ruta
            int xr = 10, yr = yPanel + 40;
            int sqR = 7;
            for (int k = 0; k < ruta.size(); k++) {
                int id  = ruta.get(k);
                Nodo nd = nodos.get(id);
                int  ord = Math.min(nd.tipo.ordinal(), COLORES_ZONA.length - 1);
                Color c = (id == nodoOrigen)  ? new Color(0x1D9E75)
                        : (id == nodoDestino) ? new Color(0xE53935)
                        : COLORES_ZONA[ord];

                // Si no cabe en esta fila, bajar
                if (xr + sqR*2 + 2 > w - 10) {
                    xr = 10;
                    yr += 22;
                }

                // Cuadrado de color
                g.setColor(c);
                g.fillRect(xr, yr - sqR, sqR*2, sqR*2);
                g.setColor(new Color(0xFFCC33));
                g.drawRect(xr, yr - sqR, sqR*2, sqR*2);

                // Número
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 6));
                g.drawString(String.valueOf(id), xr + 2, yr + 3);

                // Flecha y peso hacia siguiente
                if (k < ruta.size() - 1) {
                    double peso = 0;
                    for (Grafo.Arista a : grafo.getVecinos(id))
                        if (a.destino == ruta.get(k+1)) { peso = a.peso; break; }
                    xr += sqR*2 + 2;
                    g.setColor(new Color(0xEF9F27));
                    g.setFont(new Font("SansSerif", Font.PLAIN, 6));
                    String pw = String.format("%.0f", peso);
                    g.drawString("→" + pw, xr, yr + 3);
                    xr += g.getFontMetrics().stringWidth("→" + pw) + 2;
                } else {
                    xr += sqR*2 + 4;
                }
            }
        } else if (nodoOrigen >= 0) {
            g.setColor(new Color(0xE53935));
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.drawString("✗ Sin camino disponible", 10, yPanel + 16);
        } else {
            g.setColor(new Color(0x3A3A5A));
            g.setFont(new Font("SansSerif", Font.PLAIN, 8));
            g.drawString("Seleccioná origen y destino", 10, yPanel + 14);
            g.drawString("y presioná Ejecutar Dijkstra", 10, yPanel + 25);
        }
    }

    private boolean enRuta(int a, int b) {
        if (ruta == null || ruta.size() < 2) return false;
        for (int i = 0; i < ruta.size() - 1; i++)
            if ((ruta.get(i)==a && ruta.get(i+1)==b) ||
                (ruta.get(i)==b && ruta.get(i+1)==a)) return true;
        return false;
    }
}