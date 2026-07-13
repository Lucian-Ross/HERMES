package hermes;

import java.awt.event.*;

public class CamaraControl implements MouseListener, MouseMotionListener, MouseWheelListener {

    private float rotX = 25f;   // inclinacion vertical inicial
    private float rotY = -30f;  // rotacion horizontal inicial
    private float zoom = 18f;   // distancia de la camara
    private float panX = 0f;
    private float panZ = 0f;

    private int lastX, lastY;
    private boolean botonIzq, botonDer;

    // ── Getters ──────────────────────────────────────────────────────────────
    public float getRotX() { return rotX; }
    public float getRotY() { return rotY; }
    public float getZoom() { return zoom; }
    public float getPanX() { return panX; }
    public float getPanZ() { return panZ; }

    // ── Mouse pressed ────────────────────────────────────────────────────────
    @Override public void mousePressed(MouseEvent e) {
        lastX = e.getX();
        lastY = e.getY();
        botonIzq = SwingUtilities.isLeftMouseButton(e);
        botonDer = SwingUtilities.isRightMouseButton(e);
    }

    // ── Mouse dragged ────────────────────────────────────────────────────────
    @Override public void mouseDragged(MouseEvent e) {
        int dx = e.getX() - lastX;
        int dy = e.getY() - lastY;
        lastX = e.getX();
        lastY = e.getY();

        if (botonIzq) {
            // Rotar la vista
            rotY += dx * 0.5f;
            rotX += dy * 0.5f;
            rotX = Math.max(-89f, Math.min(89f, rotX)); // limitar inclinacion
        }
        if (botonDer) {
            // Paneo
            panX += dx * 0.05f;
            panZ += dy * 0.05f;
        }
    }

    // ── Scroll = zoom ────────────────────────────────────────────────────────
    @Override public void mouseWheelMoved(MouseWheelEvent e) {
        zoom += e.getWheelRotation() * 0.8f;
        zoom = Math.max(4f, Math.min(50f, zoom));
    }

    // ── Métodos no usados ────────────────────────────────────────────────────
    @Override public void mouseClicked(MouseEvent e)  {}
    @Override public void mouseReleased(MouseEvent e) { botonIzq = botonDer = false; }
    @Override public void mouseEntered(MouseEvent e)  {}
    @Override public void mouseExited(MouseEvent e)   {}
    @Override public void mouseMoved(MouseEvent e)    {}
}

// Ayuda a no importar javax.swing.SwingUtilities en la clase
class SwingUtilities {
    static boolean isLeftMouseButton(MouseEvent e)  { return e.getButton() == MouseEvent.BUTTON1; }
    static boolean isRightMouseButton(MouseEvent e) { return e.getButton() == MouseEvent.BUTTON3; }
}
