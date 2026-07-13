package hermes;

import com.jogamp.opengl.*;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.gl2.GLUT;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class Hospital3D implements GLEventListener {

    private Grafo         grafo;
    private CamaraControl camara;
    private List<Integer> ruta;
    private int           nodoOrigen  = -1;
    private int           nodoDestino = -1;
    private List<Integer> paradas     = new ArrayList<>();
    // ── Tooltips de habitaciones ──────────────────────────────────────────────
    private Set<Integer>  nodosVisitados  = new HashSet<>();
    private float[]       tooltipOffsets  = null; // offset flotante por nodo
    private GLU           glu;
    private GLUT          glut;
    private long          tiempoInicio;
    

    private static final float[][] COLORES = {
        {0.22f, 0.54f, 0.85f},  // ENTRADA
        {0.90f, 0.22f, 0.21f},  // EMERGENCIAS
        {0.56f, 0.14f, 0.67f},  // CIRUGIA
        {0.96f, 0.32f, 0.12f},  // UCI
        {0.11f, 0.62f, 0.46f},  // FARMACIA
        {0.01f, 0.61f, 0.90f},  // RADIOLOGIA
        {0.98f, 0.55f, 0.00f},  // PEDIATRIA
        {0.91f, 0.12f, 0.39f},  // CARDIOLOGIA
        {0.26f, 0.63f, 0.28f},  // LABORATORIO
        {0.43f, 0.30f, 0.25f},  // ADMINISTRACION
        {0.53f, 0.53f, 0.50f},  // ASCENSOR
        {0.71f, 0.70f, 0.68f},  // PASILLO
        {0.95f, 0.78f, 0.10f},  // PUENTE
        {0.20f, 0.80f, 0.90f},  // HELIPUERTO
        {0.30f, 0.72f, 0.35f},  // JARDIN
        {0.85f, 0.55f, 0.20f},  // CAFETERIA
    };

    // Edificio Principal
    private static final float EW    = 11.0f;
    private static final float ED    =  6.0f;
    private static final float HP    =  4.0f;
    private static final float PISOS =  5;

    // Ala Urgencias
    private static final float UW = 9.0f;
    private static final float UD = 6.0f;
    private static final float UX = -10.0f;

    // Torre Laboratorios
    private static final float LW = 8.0f;
    private static final float LD = 6.0f;
    private static final float LX = 14.0f;

    // ── Robot animado ─────────────────────────────────────────────────────────
    private float   robotX, robotY, robotZ;         // posición actual
    private int     robotSegmento    = 0;           // segmento de ruta actual
    private float   robotProgreso    = 0f;          // 0.0 a 1.0 en el segmento
    private float   robotAngulo      = 0f;          // orientación en Y
    private boolean robotActivo      = false;
    private boolean robotBackflip    = false;
    private float   backflipAngulo   = 0f;
    private float   backflipVel      = 0f;
    private int     robotParadaActual = 0;
    private long    tiempoParada      = 0;
    private boolean enParada          = false;
    private static final float ROBOT_VEL = 1.8f;   // unidades por segundo

    public Hospital3D(Grafo grafo, CamaraControl camara) {
        this.grafo       = grafo;
        this.camara      = camara;
        this.tiempoInicio = System.currentTimeMillis();
    }

    public void setRuta(List<Integer> ruta, int origen, int destino) {
        nodosVisitados = new HashSet<>();
        tooltipOffsets = new float[grafo.size()];
        nodosVisitados = new HashSet<>();
        this.ruta        = ruta;
        this.nodoOrigen  = origen;
        this.nodoDestino = destino;
        
    }
    // ── Ruta múltiple con paradas intermedias ─────────────────────────────────
    public void setRutaMultiple(List<Integer> rutaCompleta, int origen,
     int destinoFinal, List<Integer> paradas) {
    nodosVisitados = new HashSet<>();
    tooltipOffsets = new float[grafo.size()];
    this.ruta        = rutaCompleta;
    this.nodoOrigen  = origen;
    this.nodoDestino = destinoFinal;
    this.paradas     = paradas;
    this.tiempoInicio = System.currentTimeMillis();
    // Iniciar robot
    if (rutaCompleta != null && !rutaCompleta.isEmpty()) {
    Nodo inicio = grafo.getNodo(rutaCompleta.get(0));
    robotX = inicio.x;
    robotY = inicio.y;
    robotZ = inicio.z;
    robotSegmento  = 0;
    robotProgreso  = 0f;
    robotActivo    = true;
    robotBackflip  = false;
    backflipAngulo = 0f;
    robotParadaActual = 0;
    enParada = false;
}
}

    // =========================================================================
    //  INIT
    // =========================================================================
    @Override
    public void init(GLAutoDrawable d) {
        GL2 gl = d.getGL().getGL2();
        glu  = new GLU();
        glut = new GLUT();

        gl.glClearColor(0.04f, 0.04f, 0.09f, 1f);
        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);
        gl.glEnable(GL2.GL_LIGHT1);
        gl.glEnable(GL2.GL_LIGHT2);
        gl.glEnable(GL2.GL_COLOR_MATERIAL);
        gl.glEnable(GL2.GL_NORMALIZE);
        gl.glShadeModel(GL2.GL_SMOOTH);
        gl.glEnable(GL2.GL_BLEND);
        gl.glBlendFunc(GL2.GL_SRC_ALPHA, GL2.GL_ONE_MINUS_SRC_ALPHA);

        // Luz principal (cenital cálida)
        float[] p0 = {15f, 60f, 25f, 1f};
        float[] a0 = {0.14f, 0.14f, 0.18f, 1f};
        float[] d0 = {0.88f, 0.85f, 0.75f, 1f};
        float[] s0 = {0.70f, 0.70f, 0.65f, 1f};
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, p0, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT,  a0, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE,  d0, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_SPECULAR, s0, 0);

        // Luz secundaria (relleno azulado)
        float[] p1 = {-20f, 25f, 45f, 1f};
        float[] d1 = {0.18f, 0.22f, 0.42f, 1f};
        gl.glLightfv(GL2.GL_LIGHT1, GL2.GL_POSITION, p1, 0);
        gl.glLightfv(GL2.GL_LIGHT1, GL2.GL_DIFFUSE,  d1, 0);

        // Luz de acento (cálida desde abajo-frontal)
        float[] p2 = {5f, 2f, -20f, 1f};
        float[] d2 = {0.12f, 0.10f, 0.08f, 1f};
        gl.glLightfv(GL2.GL_LIGHT2, GL2.GL_POSITION, p2, 0);
        gl.glLightfv(GL2.GL_LIGHT2, GL2.GL_DIFFUSE,  d2, 0);

        gl.glColorMaterial(GL2.GL_FRONT_AND_BACK, GL2.GL_AMBIENT_AND_DIFFUSE);
        float[] spec = {0.55f, 0.55f, 0.55f, 1f};
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, spec, 0);
        gl.glMaterialf(GL2.GL_FRONT,  GL2.GL_SHININESS, 56f);
    }

    @Override
    public void reshape(GLAutoDrawable d, int x, int y, int w, int h) {
        GL2 gl = d.getGL().getGL2();
        gl.glViewport(0, 0, w, h);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(36.0, (double) w / h, 0.1, 700.0);
        gl.glMatrixMode(GL2.GL_MODELVIEW);
    }

    // =========================================================================
    //  DISPLAY
    // =========================================================================
    @Override
    public void display(GLAutoDrawable d) {
        GL2 gl = d.getGL().getGL2();
        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();

        float zoom = camara.getZoom();
        glu.gluLookAt(0, zoom * 0.50f, zoom,
                      0, 10, 0,
                      0, 1,  0);

        gl.glTranslatef(camara.getPanX(), 0, camara.getPanZ());
        gl.glRotatef(camara.getRotX(), 1, 0, 0);
        gl.glRotatef(camara.getRotY(), 0, 1, 0);
        gl.glTranslatef(-6.0f, -HP * PISOS / 2, -ED / 2);
        // Actualizar robot (delta tiempo)
        float delta = 1.0f / 60f;
        if (robotBackflip) {
        backflipAngulo += backflipVel * 3.5f;
        if (backflipAngulo >= 360f) {
        backflipAngulo = 0f;
        robotBackflip  = false;
    }
} else {
    actualizarRobot(delta);
}

        dibujarSuelo(gl);
        dibujarEdificioPrincipal(gl);
        dibujarEdificioUrgencias(gl);
        dibujarTorreLaboratorios(gl);
        dibujarPuentes(gl);
        dibujarExterior(gl);
        dibujarNodos(gl);
        dibujarAristas(gl);
        if (ruta != null && ruta.size() > 1) dibujarRuta(gl);
        dibujarRobot(gl);
        dibujarTooltips(gl);

        gl.glFlush();
    }

    @Override public void dispose(GLAutoDrawable d) {}

    // =========================================================================
    //  SUELO DEL CAMPUS
    // =========================================================================
    private void dibujarRobot(GL2 gl) {
    if (!robotActivo && !robotBackflip) return;

    gl.glPushMatrix();
    gl.glTranslatef(robotX, robotY + 0.55f, robotZ);
    gl.glRotatef(robotAngulo, 0, 1, 0);

    // ── Backflip al llegar al final ───────────────────────────────────────
    if (robotBackflip) {
        gl.glRotatef(backflipAngulo, 1, 0, 0);
    }

    // ── Sombra en el suelo ────────────────────────────────────────────────
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glDepthMask(false);
    gl.glColor4f(0f, 0f, 0f, 0.25f);
    gl.glPushMatrix();
    gl.glTranslatef(0f, -robotY - 0.52f, 0f);
    gl.glScalef(1f, 0.01f, 1f);
    glut.glutSolidCube(1.0f);
    gl.glPopMatrix();
    gl.glDepthMask(true);
    gl.glEnable(GL2.GL_LIGHTING);

    float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;

    // ── Ruedas animadas (6 ruedas como en la foto) ────────────────────────
    float giroRueda = robotActivo ? t * 280f : 0f;
    float[][] posRuedas = {
        {-0.32f, -0.22f, -0.32f},  // delantera izq
        {-0.32f, -0.22f,  0.32f},  // delantera der
        { 0.00f, -0.22f, -0.34f},  // media izq
        { 0.00f, -0.22f,  0.34f},  // media der
        { 0.32f, -0.22f, -0.32f},  // trasera izq
        { 0.32f, -0.22f,  0.32f},  // trasera der
    };
    for (float[] rw : posRuedas) {
        gl.glPushMatrix();
        gl.glTranslatef(rw[0], rw[1], rw[2]);
        gl.glRotatef(giroRueda, 0, 0, 1);
        // Neumático negro
        gl.glColor3f(0.10f, 0.10f, 0.10f);
        gl.glPushMatrix();
        gl.glScalef(0.12f, 0.22f, 0.22f);
        glut.glutSolidCube(1f);
        gl.glPopMatrix();
        // Aro amarillo
        gl.glColor3f(0.92f, 0.78f, 0.05f);
        gl.glPushMatrix();
        gl.glScalef(0.04f, 0.18f, 0.18f);
        glut.glutSolidCube(1f);
        gl.glPopMatrix();
        // Centro negro
        gl.glColor3f(0.15f, 0.15f, 0.15f);
        gl.glPushMatrix();
        gl.glScalef(0.06f, 0.08f, 0.08f);
        glut.glutSolidCube(1f);
        gl.glPopMatrix();
        gl.glPopMatrix();
    }

    // ── Chasis negro inferior ─────────────────────────────────────────────
    gl.glColor3f(0.12f, 0.12f, 0.14f);
    gl.glPushMatrix();
    gl.glScalef(0.80f, 0.18f, 0.75f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();

    // ── Cuerpo blanco principal ───────────────────────────────────────────
    gl.glColor3f(0.92f, 0.92f, 0.94f);
    gl.glPushMatrix();
    gl.glTranslatef(0f, 0.18f, 0f);
    gl.glScalef(0.74f, 0.32f, 0.68f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();

    // ── Franja amarilla horizontal ────────────────────────────────────────
    gl.glColor3f(0.92f, 0.78f, 0.05f);
    gl.glPushMatrix();
    gl.glTranslatef(0f, 0.30f, 0f);
    gl.glScalef(0.76f, 0.03f, 0.70f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();

    // ── Techo negro brillante ─────────────────────────────────────────────
    gl.glColor3f(0.08f, 0.08f, 0.10f);
    gl.glPushMatrix();
    gl.glTranslatef(0f, 0.40f, 0f);
    gl.glScalef(0.70f, 0.16f, 0.64f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();

    // ── Visera / sensor frontal (negro con ventana) ───────────────────────
    gl.glColor3f(0.10f, 0.10f, 0.12f);
    gl.glPushMatrix();
    gl.glTranslatef(-0.36f, 0.16f, 0f);
    gl.glScalef(0.06f, 0.22f, 0.55f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();
    // Vidrio del sensor
    gl.glDepthMask(false);
    gl.glColor4f(0.20f, 0.55f, 0.80f, 0.45f);
    gl.glPushMatrix();
    gl.glTranslatef(-0.39f, 0.16f, 0f);
    gl.glScalef(0.04f, 0.16f, 0.45f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();
    gl.glDepthMask(true);

    // ── Cámaras frontales (2 lentes) ─────────────────────────────────────
    gl.glColor3f(0.08f, 0.08f, 0.08f);
    for (float cz : new float[]{-0.10f, 0.10f}) {
        gl.glPushMatrix();
        gl.glTranslatef(-0.40f, 0.16f, cz);
        glut.glutSolidSphere(0.055, 10, 10);
        gl.glPopMatrix();
        // Reflejo lente
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(0.20f, 0.50f, 0.80f);
        gl.glPushMatrix();
        gl.glTranslatef(-0.41f, 0.17f, cz + 0.01f);
        glut.glutSolidSphere(0.025, 8, 8);
        gl.glPopMatrix();
        gl.glEnable(GL2.GL_LIGHTING);
    }

    // ── Luces LED frontales (amarillo) ────────────────────────────────────
    gl.glDisable(GL2.GL_LIGHTING);
    float ledBrillo = 0.7f + 0.3f * (float)Math.sin(t * 5.0f);
    gl.glColor3f(0.92f * ledBrillo, 0.78f * ledBrillo, 0.05f);
    for (float cz : new float[]{-0.18f, -0.06f, 0.06f, 0.18f}) {
        gl.glPushMatrix();
        gl.glTranslatef(-0.38f, -0.05f, cz);
        gl.glScalef(0.03f, 0.04f, 0.04f);
        glut.glutSolidCube(1f);
        gl.glPopMatrix();
    }
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Antena ────────────────────────────────────────────────────────────
    gl.glColor3f(0.25f, 0.25f, 0.30f);
    gl.glPushMatrix();
    gl.glTranslatef(0.15f, 0.50f, -0.05f);
    gl.glScalef(0.03f, 0.55f, 0.03f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();
    // Punta antena pulsante
    gl.glDisable(GL2.GL_LIGHTING);
    float pulsoAnt = 0.5f + 0.5f * (float)Math.sin(t * 6f);
    gl.glColor3f(0.10f, 0.90f * pulsoAnt, 0.20f * pulsoAnt);
    gl.glPushMatrix();
    gl.glTranslatef(0.15f, 0.80f, -0.05f);
    glut.glutSolidSphere(0.04, 8, 8);
    gl.glPopMatrix();
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Compartimento de carga (caja translúcida encima) ──────────────────
    gl.glDepthMask(false);
    gl.glColor4f(0.30f, 0.55f, 0.80f, 0.20f);
    gl.glPushMatrix();
    gl.glTranslatef(0f, 0.58f, 0f);
    gl.glScalef(0.50f, 0.18f, 0.44f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();
    gl.glDepthMask(true);
    // Cruz en el compartimento
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.90f, 0.15f, 0.15f);
    gl.glPushMatrix();
    gl.glTranslatef(0f, 0.59f, -0.23f);
    gl.glScalef(0.20f, 0.07f, 0.03f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();
    gl.glPushMatrix();
    gl.glTranslatef(0f, 0.59f, -0.23f);
    gl.glScalef(0.07f, 0.20f, 0.03f);
    glut.glutSolidCube(1f);
    gl.glPopMatrix();
    gl.glEnable(GL2.GL_LIGHTING);

    gl.glPopMatrix(); // fin robot
   }
    private void actualizarRobot(float deltaSeg) {
    if (!robotActivo || ruta == null || ruta.size() < 2) return;

    // Si está en parada intermedia espera 1.2 segundos
    if (enParada) {
        if (System.currentTimeMillis() - tiempoParada > 1200) {
            enParada = false;
        }
        return;
    }

    robotProgreso += deltaSeg * ROBOT_VEL;

    while (robotProgreso >= 1.0f && robotSegmento < ruta.size() - 1) {
        robotProgreso -= 1.0f;
        robotSegmento++;
        // Marcar nodo como visitado para mostrar tooltip
        int nodoLlegada = ruta.get(robotSegmento);
        nodosVisitados.add(nodoLlegada);

        // Verificar si llegó a una parada intermedia
        int nodoActual = ruta.get(robotSegmento);
        if (paradas != null && paradas.contains(nodoActual)
                && nodoActual != nodoDestino) {
            enParada   = true;
            tiempoParada = System.currentTimeMillis();
            robotProgreso = 0f;
        }

        // Llegó al final — activar backflip
        if (robotSegmento >= ruta.size() - 1) {
            robotActivo   = false;
            robotBackflip = true;
            backflipAngulo = 0f;
            backflipVel    = 8f;
            return;
        }
    }

    if (robotSegmento >= ruta.size() - 1) return;

    // Interpolación de posición
    Nodo a = grafo.getNodo(ruta.get(robotSegmento));
    Nodo b = grafo.getNodo(ruta.get(robotSegmento + 1));
    float p = robotProgreso;
    robotX = a.x + (b.x - a.x) * p;
    robotY = a.y + (b.y - a.y) * p;
    robotZ = a.z + (b.z - a.z) * p;

    // Orientación del robot hacia donde va
    float dx = b.x - a.x;
    float dz = b.z - a.z;
    if (Math.abs(dx) > 0.01f || Math.abs(dz) > 0.01f)
        robotAngulo = (float)Math.toDegrees(Math.atan2(dx, dz));
}
    private void dibujarSuelo(GL2 gl) {
    gl.glDisable(GL2.GL_LIGHTING);

    // Base oscura total
    gl.glColor3f(0.03f, 0.03f, 0.05f);
    dibujarCaja(gl, UX - 4f, -0.52f, -14f, 46f, 0.52f, 33f);

    // Superficie principal (muy oscura)
    gl.glColor3f(0.05f, 0.05f, 0.07f);
    dibujarCaja(gl, UX - 2f, 0f, -13f, 42f, 0.04f, 30f);

    // Cuadrícula neón azul en el suelo
    gl.glColor3f(0.05f, 0.08f, 0.22f);
    gl.glLineWidth(0.6f);
    gl.glBegin(GL2.GL_LINES);
    for (float xi = UX - 2f; xi <= 24f; xi += 1.5f) {
        gl.glVertex3f(xi, 0.05f, -13f);
        gl.glVertex3f(xi, 0.05f,  17f);
    }
    for (float zi = -13f; zi <= 17f; zi += 1.5f) {
        gl.glVertex3f(UX - 2f, 0.05f, zi);
        gl.glVertex3f(24f,     0.05f, zi);
    }
    gl.glEnd();
    gl.glLineWidth(1f);

    // Líneas de carril del robot (amarillo neón)
    gl.glColor3f(0.55f, 0.48f, 0.05f);
    gl.glLineWidth(2f);
    gl.glBegin(GL2.GL_LINES);
    // Carril horizontal
    gl.glVertex3f(UX + UW, 0.07f, 2.9f);
    gl.glVertex3f(LX,      0.07f, 2.9f);
    // Carril vertical edificio principal
    gl.glVertex3f(5.4f, 0.07f, 0.0f);
    gl.glVertex3f(5.4f, 0.07f, 5.5f);
    gl.glEnd();
    gl.glLineWidth(1f);

    // Baldosas vestíbulo principal (cuadrícula más detallada)
    for (int bx = 0; bx < 5; bx++) {
        for (int bz = 0; bz < 4; bz++) {
            float cx = 0.4f + bx * 2.1f;
            float cz = -0.2f + bz * 1.5f;
            boolean par = (bx + bz) % 2 == 0;
            gl.glColor3f(par ? 0.07f : 0.04f,
                         par ? 0.07f : 0.04f,
                         par ? 0.12f : 0.08f);
            dibujarCaja(gl, cx, 0.04f, cz, 1.95f, 0.03f, 1.4f);
        }
    }

    // Senderos peatonales con borde neón
    gl.glColor3f(0.06f, 0.06f, 0.10f);
    dibujarCaja(gl, 3.5f, 0.05f, -13f, 4.0f, 0.02f, 14f);
    dibujarCaja(gl, UX + 1.5f, 0.05f, -13f, 6.0f, 0.02f, 8f);
    dibujarCaja(gl, LX + 1.5f, 0.05f, -8f,  5.0f, 0.02f, 8f);
    // Bordes de sendero
    gl.glColor3f(0.10f, 0.15f, 0.45f);
    gl.glLineWidth(1f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(3.5f, 0.07f, -13f);  gl.glVertex3f(3.5f,  0.07f, 1f);
    gl.glVertex3f(7.5f, 0.07f, -13f);  gl.glVertex3f(7.5f,  0.07f, 1f);
    gl.glEnd();
    gl.glLineWidth(1f);

    // Líneas de estacionamiento (azul neón tenue)
    gl.glColor3f(0.08f, 0.10f, 0.30f);
    gl.glLineWidth(0.8f);
    gl.glBegin(GL2.GL_LINES);
    for (float xi = UX - 1f; xi <= 24f; xi += 3.0f) {
        gl.glVertex3f(xi, 0.06f, -12.5f);
        gl.glVertex3f(xi, 0.06f,  -8.0f);
    }
    gl.glEnd();
    gl.glLineWidth(1f);

    // Círculos de luz en el suelo (reflejos de farolas)
    gl.glDepthMask(false);
    float[][] farolas = {{2f,-8f},{6f,-8f},{10f,-8f},{-5f,-8f},{18f,-8f}};
    for (float[] f : farolas) {
        gl.glColor4f(0.10f, 0.12f, 0.30f, 0.18f);
        dibujarCaja(gl, f[0]-1.2f, 0.06f, f[1]-1.2f, 2.4f, 0.01f, 2.4f);
    }
    gl.glDepthMask(true);

    gl.glEnable(GL2.GL_LIGHTING);
}

    // =========================================================================
    //  EDIFICIO PRINCIPAL — estructura completa con detalles
    // =========================================================================
    private void dibujarEdificioPrincipal(GL2 gl) {
        float ox = 0f, oz = 0f;

        for (int p = 0; p < (int)PISOS; p++) {
            float yB = p * HP;
            dibujarPisoGenerico(gl, ox, yB, oz, EW, ED, HP,
                new float[]{0.30f, 0.50f, 0.90f}, p, "PRINCIPAL");
        }

        // Losa azotea con pretil
        float yTop = PISOS * HP;
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glColor3f(0.12f, 0.14f, 0.20f);
        dibujarCaja(gl, ox - 0.25f, yTop, oz - 0.25f, EW + 0.5f, 0.22f, ED + 0.5f);
        // Pretil
        gl.glColor3f(0.16f, 0.18f, 0.26f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz - 0.25f, EW + 0.5f, 0.55f, 0.12f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz + ED + 0.13f, EW + 0.5f, 0.55f, 0.12f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz, 0.12f, 0.55f, ED);
        dibujarCaja(gl, ox + EW + 0.13f, yTop + 0.22f, oz, 0.12f, 0.55f, ED);

        dibujarDetallesEdificioPrincipal(gl, yTop);
    }

    // ── Un piso genérico: losa, columnas, ventanas, muros interiores ──────────
    private void dibujarPisoGenerico(GL2 gl,
        float ox, float yB, float oz, float ancho, float prof, float alto,
        float[] tinte, int numPiso, String tag) {

    gl.glEnable(GL2.GL_LIGHTING);

    // ── Losa del piso — concreto oscuro con borde neón ────────────────────
    gl.glColor3f(0.06f, 0.06f, 0.09f);
    dibujarCaja(gl, ox - 0.20f, yB - 0.14f, oz - 0.20f,
                ancho + 0.40f, 0.14f, prof + 0.40f);
    // Borde luminoso de la losa
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(tinte[0] * 0.6f, tinte[1] * 0.6f, tinte[2] * 0.9f);
    gl.glLineWidth(1.5f);
    gl.glBegin(GL2.GL_LINE_LOOP);
    gl.glVertex3f(ox - 0.20f, yB,          oz - 0.20f);
    gl.glVertex3f(ox + ancho + 0.20f, yB,  oz - 0.20f);
    gl.glVertex3f(ox + ancho + 0.20f, yB,  oz + prof + 0.20f);
    gl.glVertex3f(ox - 0.20f, yB,          oz + prof + 0.20f);
    gl.glEnd();
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Columnas estructurales — perfiles de acero oscuro ────────────────
    int nCols = 4;
    float stepX = ancho / (nCols - 1);
    for (int c = 0; c < nCols; c++) {
        float cx = ox + c * stepX;

        // Perfil principal
        gl.glColor3f(0.10f, 0.11f, 0.16f);
        dibujarCaja(gl, cx - 0.10f, yB, oz - 0.26f, 0.20f, alto, 0.20f);
        dibujarCaja(gl, cx - 0.10f, yB, oz + prof + 0.06f, 0.20f, alto, 0.20f);

        // Línea neón vertical en columna
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(tinte[0] * 0.5f, tinte[1] * 0.5f, tinte[2] * 1.0f);
        gl.glLineWidth(1.2f);
        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(cx, yB, oz - 0.16f);
        gl.glVertex3f(cx, yB + alto, oz - 0.16f);
        gl.glVertex3f(cx, yB, oz + prof + 0.16f);
        gl.glVertex3f(cx, yB + alto, oz + prof + 0.16f);
        gl.glEnd();
        gl.glLineWidth(1f);
        gl.glEnable(GL2.GL_LIGHTING);

        // Capitel metálico
        gl.glColor3f(0.14f, 0.15f, 0.22f);
        dibujarCaja(gl, cx - 0.16f, yB + alto - 0.18f, oz - 0.32f,
                    0.32f, 0.18f, 0.32f);
        dibujarCaja(gl, cx - 0.16f, yB + alto - 0.18f, oz + prof - 0.00f,
                    0.32f, 0.18f, 0.32f);
    }

    // ── Vigas horizontales entre columnas ─────────────────────────────────
    gl.glColor3f(0.09f, 0.10f, 0.14f);
    dibujarCaja(gl, ox, yB + alto - 0.12f, oz - 0.22f, ancho, 0.12f, 0.12f);
    dibujarCaja(gl, ox, yB + alto - 0.12f, oz + prof + 0.10f, ancho, 0.12f, 0.12f);
    // Viga neón
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(tinte[0] * 0.4f, tinte[1] * 0.4f, tinte[2] * 0.85f);
    gl.glLineWidth(1.4f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(ox, yB + alto - 0.01f, oz - 0.16f);
    gl.glVertex3f(ox + ancho, yB + alto - 0.01f, oz - 0.16f);
    gl.glVertex3f(ox, yB + alto - 0.01f, oz + prof + 0.16f);
    gl.glVertex3f(ox + ancho, yB + alto - 0.01f, oz + prof + 0.16f);
    gl.glEnd();
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Fachada frontal: paneles de vidrio oscuro con marcos ──────────────
    float segW = stepX - 0.20f;
    for (int c = 0; c < nCols - 1; c++) {
        float wx = ox + c * stepX + 0.10f;

        // Antepecho inferior (concreto oscuro)
        gl.glColor3f(0.08f, 0.08f, 0.12f);
        dibujarCaja(gl, wx, yB, oz - 0.12f, segW, alto * 0.18f, 0.12f);
        // Dintel superior
        dibujarCaja(gl, wx, yB + alto * 0.80f, oz - 0.12f, segW, alto * 0.20f, 0.12f);

        // Marco metálico oscuro de la ventana
        gl.glColor3f(0.12f, 0.13f, 0.20f);
        // Jamba izq
        dibujarCaja(gl, wx, yB + alto*0.18f, oz - 0.12f,
                    segW * 0.06f, alto * 0.62f, 0.12f);
        // Jamba der
        dibujarCaja(gl, wx + segW*0.94f, yB + alto*0.18f, oz - 0.12f,
                    segW * 0.06f, alto * 0.62f, 0.12f);

        // Vidrio principal (oscuro, azulado)
        gl.glDepthMask(false);
        gl.glColor4f(0.04f + tinte[0]*0.08f,
                     0.06f + tinte[1]*0.06f,
                     0.14f + tinte[2]*0.18f, 0.35f);
        dibujarCaja(gl, wx + segW*0.06f, yB + alto*0.18f, oz - 0.10f,
                    segW * 0.88f, alto * 0.62f, 0.08f);

        // Reflejo diagonal (línea brillante en el vidrio)
        gl.glColor4f(tinte[0]*0.3f, tinte[1]*0.3f, tinte[2]*0.8f, 0.18f);
        dibujarCaja(gl, wx + segW*0.08f, yB + alto*0.48f, oz - 0.09f,
                    segW * 0.18f, alto * 0.28f, 0.04f);
        gl.glColor4f(0.55f, 0.70f, 1.00f, 0.07f);
        dibujarCaja(gl, wx + segW*0.06f, yB + alto*0.60f, oz - 0.09f,
                    segW * 0.88f, alto * 0.05f, 0.04f);
        gl.glDepthMask(true);

        // Línea neón en marco de ventana
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(tinte[0]*0.5f, tinte[1]*0.5f, tinte[2]*1.0f);
        gl.glLineWidth(0.8f);
        gl.glBegin(GL2.GL_LINE_LOOP);
        gl.glVertex3f(wx + segW*0.06f, yB + alto*0.18f, oz - 0.13f);
        gl.glVertex3f(wx + segW*0.94f, yB + alto*0.18f, oz - 0.13f);
        gl.glVertex3f(wx + segW*0.94f, yB + alto*0.80f, oz - 0.13f);
        gl.glVertex3f(wx + segW*0.06f, yB + alto*0.80f, oz - 0.13f);
        gl.glEnd();
        gl.glLineWidth(1f);
        gl.glEnable(GL2.GL_LIGHTING);
    }

    // ── Pared posterior (muy transparente) ───────────────────────────────
    gl.glDepthMask(false);
    gl.glColor4f(0.05f + tinte[0]*0.04f, 0.05f + tinte[1]*0.04f,
                 0.08f + tinte[2]*0.06f, 0.12f);
    dibujarCaja(gl, ox, yB, oz + prof, ancho, alto, 0.10f);
    // Paredes laterales
    gl.glColor4f(0.05f, 0.05f, 0.08f, 0.10f);
    dibujarCaja(gl, ox - 0.10f, yB, oz, 0.10f, alto, prof);
    dibujarCaja(gl, ox + ancho, yB, oz, 0.10f, alto, prof);
    gl.glDepthMask(true);

    // ── Ventanas laterales pequeñas con neón ──────────────────────────────
    gl.glDepthMask(false);
    gl.glColor4f(tinte[0]*0.10f, tinte[1]*0.10f, tinte[2]*0.25f, 0.22f);
    dibujarCaja(gl, ox - 0.09f, yB + alto*0.30f, oz + prof*0.20f,
                0.06f, alto*0.35f, prof*0.22f);
    dibujarCaja(gl, ox - 0.09f, yB + alto*0.30f, oz + prof*0.58f,
                0.06f, alto*0.35f, prof*0.22f);
    dibujarCaja(gl, ox + ancho + 0.03f, yB + alto*0.30f, oz + prof*0.20f,
                0.06f, alto*0.35f, prof*0.22f);
    dibujarCaja(gl, ox + ancho + 0.03f, yB + alto*0.30f, oz + prof*0.58f,
                0.06f, alto*0.35f, prof*0.22f);
    gl.glDepthMask(true);
    // Marcos neón ventanas laterales
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(tinte[0]*0.4f, tinte[1]*0.4f, tinte[2]*0.9f);
    gl.glLineWidth(0.7f);
    for (float pz : new float[]{oz + prof*0.20f, oz + prof*0.58f}) {
        gl.glBegin(GL2.GL_LINE_LOOP);
        gl.glVertex3f(ox - 0.10f, yB + alto*0.30f, pz);
        gl.glVertex3f(ox - 0.10f, yB + alto*0.65f, pz);
        gl.glVertex3f(ox - 0.10f, yB + alto*0.65f, pz + prof*0.22f);
        gl.glVertex3f(ox - 0.10f, yB + alto*0.30f, pz + prof*0.22f);
        gl.glEnd();
        gl.glBegin(GL2.GL_LINE_LOOP);
        gl.glVertex3f(ox + ancho + 0.10f, yB + alto*0.30f, pz);
        gl.glVertex3f(ox + ancho + 0.10f, yB + alto*0.65f, pz);
        gl.glVertex3f(ox + ancho + 0.10f, yB + alto*0.65f, pz + prof*0.22f);
        gl.glVertex3f(ox + ancho + 0.10f, yB + alto*0.30f, pz + prof*0.22f);
        gl.glEnd();
    }
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Muros interiores (muy transparentes) ─────────────────────────────
    gl.glDepthMask(false);
    gl.glColor4f(0.08f + tinte[0]*0.04f, 0.08f + tinte[1]*0.04f,
                 0.12f + tinte[2]*0.04f, 0.08f);
    dibujarCaja(gl, ox + ancho*0.45f, yB, oz + 0.05f,
                0.08f, alto * 0.88f, prof * 0.85f);
    dibujarCaja(gl, ox + 0.15f, yB, oz + prof*0.50f,
                ancho * 0.35f, alto * 0.88f, 0.08f);
    dibujarCaja(gl, ox + ancho*0.55f, yB, oz + prof*0.50f,
                ancho * 0.40f, alto * 0.88f, 0.08f);
    gl.glDepthMask(true);

    // ── Cielo raso oscuro con ductos y luces neón ─────────────────────────
    float yTecho = yB + alto - 0.16f;
    gl.glEnable(GL2.GL_LIGHTING);
    gl.glColor3f(0.05f, 0.05f, 0.08f);
    dibujarCaja(gl, ox, yTecho, oz, ancho, 0.10f, prof);
    // Ducto principal
    gl.glColor3f(0.10f, 0.11f, 0.16f);
    dibujarCaja(gl, ox + ancho*0.18f, yTecho - 0.18f, oz + 0.10f,
                ancho * 0.60f, 0.18f, 0.28f);
    // Tuberías laterales
    gl.glColor3f(0.14f, 0.12f, 0.09f);
    dibujarCaja(gl, ox + 0.25f, yTecho - 0.08f, oz + prof*0.28f,
                ancho * 0.80f, 0.08f, 0.10f);

    // Luminarias neón en techo
    gl.glDisable(GL2.GL_LIGHTING);
    float pulsoLuz = 0.80f + 0.20f *
        (float)Math.sin((System.currentTimeMillis() - tiempoInicio) / 1000.0f * 1.5f);
    gl.glColor3f(tinte[0]*0.4f*pulsoLuz, tinte[1]*0.4f*pulsoLuz,
                 tinte[2]*0.9f*pulsoLuz);
    for (int lx = 0; lx < 3; lx++) {
        float lox = ox + 0.70f + lx * (ancho * 0.30f);
        // Tubo neón
        gl.glLineWidth(2.5f);
        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(lox, yTecho - 0.01f, oz + prof*0.18f);
        gl.glVertex3f(lox + ancho*0.20f, yTecho - 0.01f, oz + prof*0.18f);
        gl.glVertex3f(lox, yTecho - 0.01f, oz + prof*0.58f);
        gl.glVertex3f(lox + ancho*0.20f, yTecho - 0.01f, oz + prof*0.58f);
        gl.glEnd();
        gl.glLineWidth(1f);
        // Halo de luz
        gl.glDepthMask(false);
        gl.glColor4f(tinte[0]*0.2f, tinte[1]*0.2f, tinte[2]*0.5f,
                     0.06f * pulsoLuz);
        dibujarCaja(gl, lox, yTecho - 0.40f, oz + prof*0.12f,
                    ancho*0.22f, 0.40f, prof*0.16f);
        dibujarCaja(gl, lox, yTecho - 0.40f, oz + prof*0.52f,
                    ancho*0.22f, 0.40f, prof*0.16f);
        gl.glDepthMask(true);
        gl.glColor3f(tinte[0]*0.4f*pulsoLuz, tinte[1]*0.4f*pulsoLuz,
                     tinte[2]*0.9f*pulsoLuz);
    }
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Número de piso con estilo neón ────────────────────────────────────
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(tinte[0]*0.6f, tinte[1]*0.6f, tinte[2]*1.0f);
    gl.glRasterPos3f(ox - 1.35f, yB + alto * 0.44f, oz - 0.12f);
    glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "P" + numPiso);
    gl.glEnable(GL2.GL_LIGHTING);
}

    // ── Detalles exclusivos del edificio principal ────────────────────────────
    private void dibujarDetallesEdificioPrincipal(GL2 gl, float yTop) {
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Helipuerto cyberpunk ───────────────────────────────────────────────
    gl.glColor3f(0.05f, 0.06f, 0.09f);
    dibujarCaja(gl, 1.5f, yTop + 0.22f, 0.6f, 8.0f, 0.10f, 4.8f);
    // H del helipuerto en neón amarillo
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.92f, 0.78f, 0.05f);
    gl.glLineWidth(3.0f);
    // Pata izq
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(4.10f, yTop + 0.34f, 1.1f);
    gl.glVertex3f(4.10f, yTop + 0.34f, 4.4f);
    // Pata der
    gl.glVertex3f(6.70f, yTop + 0.34f, 1.1f);
    gl.glVertex3f(6.70f, yTop + 0.34f, 4.4f);
    // Travesaño
    gl.glVertex3f(4.10f, yTop + 0.34f, 2.75f);
    gl.glVertex3f(6.70f, yTop + 0.34f, 2.75f);
    gl.glEnd();
    gl.glLineWidth(1f);
    // Círculo neón helipuerto
    gl.glColor3f(0.92f, 0.78f, 0.05f);
    gl.glLineWidth(2.0f);
    gl.glBegin(GL2.GL_LINE_LOOP);
    for (int a = 0; a < 48; a++) {
        double ang = 2 * Math.PI * a / 48;
        gl.glVertex3f(5.5f + 2.2f*(float)Math.cos(ang), yTop + 0.34f,
                      2.85f + 2.2f*(float)Math.sin(ang));
    }
    gl.glEnd();
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Mástil
    gl.glColor3f(0.12f, 0.12f, 0.18f);
    dibujarCaja(gl, 9.3f, yTop + 0.22f, 0.4f, 0.14f, 2.8f, 0.14f);
    // Luz pulsante en mástil
    float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;
    float pulso = 0.5f + 0.5f * (float)Math.sin(t * 4.0f);
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.88f * pulso, 0.10f, 0.10f);
    gl.glPushMatrix();
    gl.glTranslatef(9.37f, yTop + 3.1f, 0.47f);
    glut.glutSolidSphere(0.12, 10, 10);
    gl.glPopMatrix();
    gl.glDepthMask(false);
    gl.glColor4f(1.0f, 0.10f, 0.10f, 0.12f * pulso);
    gl.glPushMatrix();
    gl.glTranslatef(9.37f, yTop + 3.1f, 0.47f);
    glut.glutSolidSphere(0.40, 10, 10);
    gl.glPopMatrix();
    gl.glDepthMask(true);
    gl.glEnable(GL2.GL_LIGHTING);

    // Cuarto técnico
    gl.glColor3f(0.07f, 0.07f, 0.10f);
    dibujarCaja(gl, 0.3f, yTop + 0.22f, 0.4f, 2.2f, 2.4f, 2.6f);
    // Bordes neón del cuarto técnico
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.10f, 0.20f, 0.70f);
    gl.glLineWidth(1f);
    gl.glBegin(GL2.GL_LINE_LOOP);
    gl.glVertex3f(0.3f,  yTop + 0.22f, 0.4f);
    gl.glVertex3f(2.5f,  yTop + 0.22f, 0.4f);
    gl.glVertex3f(2.5f,  yTop + 2.62f, 0.4f);
    gl.glVertex3f(0.3f,  yTop + 2.62f, 0.4f);
    gl.glEnd();
    gl.glEnable(GL2.GL_LIGHTING);

    // Unidades A/C
    gl.glColor3f(0.09f, 0.10f, 0.14f);
    for (float acx = 2.5f; acx < 5f; acx += 1.4f) {
        dibujarCaja(gl, acx, yTop + 0.22f, 4.8f, 1.0f, 0.65f, 0.80f);
        gl.glColor3f(0.12f, 0.14f, 0.20f);
        dibujarCaja(gl, acx + 0.05f, yTop + 0.22f, 4.86f, 0.9f, 0.60f, 0.06f);
        gl.glColor3f(0.09f, 0.10f, 0.14f);
    }

    // ── Cruz médica neón azul ─────────────────────────────────────────────
    float emR = 0.05f, emG = 0.35f, emB = 1.0f;
    float[] emision = {emR, emG, emB, 1.0f};
    gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_EMISSION, emision, 0);
    gl.glColor3f(0.10f, 0.45f, 1.00f);
    dibujarCaja(gl, 4.70f, yTop + 0.22f, 2.2f, 0.55f, 3.0f, 0.50f);
    dibujarCaja(gl, 3.15f, yTop + 1.30f, 2.2f, 3.70f, 0.60f, 0.50f);
    float[] sinEmision = {0.0f, 0.0f, 0.0f, 1.0f};
    gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_EMISSION, sinEmision, 0);
    // Halo neón de la cruz
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glDepthMask(false);
    gl.glColor4f(0.10f, 0.40f, 1.00f, 0.15f);
    dibujarCaja(gl, 4.40f, yTop + 0.10f, 2.0f, 1.15f, 3.3f, 0.90f);
    dibujarCaja(gl, 2.90f, yTop + 1.10f, 2.0f, 4.20f, 1.00f, 0.90f);
    gl.glDepthMask(true);
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Letrero HOSPITAL HERMES — neón ────────────────────────────────────
    gl.glColor3f(0.04f, 0.06f, 0.18f);
    dibujarCaja(gl, 2.5f, yTop + 0.22f, -0.48f, 6.0f, 1.20f, 0.28f);
    // Borde neón del letrero
    gl.glDisable(GL2.GL_LIGHTING);
    float pulsoLetrero = 0.75f + 0.25f * (float)Math.sin(t * 1.2f);
    gl.glColor3f(0.15f * pulsoLetrero, 0.45f * pulsoLetrero,
                 1.00f * pulsoLetrero);
    gl.glLineWidth(1.5f);
    gl.glBegin(GL2.GL_LINE_LOOP);
    gl.glVertex3f(2.5f, yTop + 0.22f, -0.48f);
    gl.glVertex3f(8.5f, yTop + 0.22f, -0.48f);
    gl.glVertex3f(8.5f, yTop + 1.42f, -0.48f);
    gl.glVertex3f(2.5f, yTop + 1.42f, -0.48f);
    gl.glEnd();
    gl.glLineWidth(1f);
    // Texto
    gl.glColor3f(0.60f, 0.80f, 1.0f);
    gl.glRasterPos3f(3.8f, yTop + 0.68f, -0.20f);
    glut.glutBitmapString(GLUT.BITMAP_HELVETICA_18, "HOSPITAL");
    gl.glEnable(GL2.GL_LIGHTING);

    // ── Pórtico de entrada cyberpunk ──────────────────────────────────────
    gl.glColor3f(0.06f, 0.07f, 0.12f);
    dibujarCaja(gl, 2.2f, 3.9f, -3.8f, 6.6f, 0.16f, 3.6f);
    // Vigas del pórtico con neón
    gl.glColor3f(0.08f, 0.09f, 0.14f);
    for (float vx : new float[]{2.5f, 5.0f, 7.5f}) {
        dibujarCaja(gl, vx, 0f, -3.6f, 0.16f, 3.9f, 0.16f);
        dibujarCaja(gl, vx, 0f, -0.4f, 0.16f, 3.9f, 0.16f);
    }
    // Líneas neón del pórtico
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.10f, 0.30f, 0.90f);
    gl.glLineWidth(1.2f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(2.2f, 3.92f, -3.8f);
    gl.glVertex3f(8.8f, 3.92f, -3.8f);
    gl.glVertex3f(2.2f, 3.92f, -0.2f);
    gl.glVertex3f(8.8f, 3.92f, -0.2f);
    gl.glEnd();
    gl.glLineWidth(1f);
    // Cubierta de vidrio pórtico
    gl.glDepthMask(false);
    gl.glColor4f(0.05f, 0.12f, 0.35f, 0.12f);
    dibujarCaja(gl, 2.4f, 3.88f, -3.6f, 6.2f, 0.14f, 3.2f);
    gl.glDepthMask(true);
    // Letrero ENTRADA
    gl.glColor3f(0.20f, 0.50f, 1.0f);
    gl.glRasterPos3f(3.5f, 3.45f, -3.3f);
    glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "ENTRADA PRINCIPAL");
    gl.glEnable(GL2.GL_LIGHTING);

    // Puertas automáticas
    gl.glDepthMask(false);
    gl.glColor4f(0.08f, 0.20f, 0.55f, 0.22f);
    dibujarCaja(gl, 3.5f, 0f, -0.08f, 1.6f, 2.8f, 0.08f);
    dibujarCaja(gl, 5.5f, 0f, -0.08f, 1.6f, 2.8f, 0.08f);
    gl.glDepthMask(true);
    // Marco puertas neón
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.10f, 0.30f, 0.90f);
    gl.glLineWidth(1f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(3.5f, 0f,   -0.12f); gl.glVertex3f(3.5f,  2.8f, -0.12f);
    gl.glVertex3f(5.1f, 0f,   -0.12f); gl.glVertex3f(5.1f,  2.8f, -0.12f);
    gl.glVertex3f(5.5f, 0f,   -0.12f); gl.glVertex3f(5.5f,  2.8f, -0.12f);
    gl.glVertex3f(7.1f, 0f,   -0.12f); gl.glVertex3f(7.1f,  2.8f, -0.12f);
    gl.glVertex3f(3.5f, 2.8f, -0.12f); gl.glVertex3f(7.1f,  2.8f, -0.12f);
    gl.glEnd();
    gl.glLineWidth(1f);

    // Farolas neón
    gl.glEnable(GL2.GL_LIGHTING);
    gl.glColor3f(0.08f, 0.08f, 0.12f);
    for (float fx : new float[]{2.0f, 9.0f}) {
        dibujarCaja(gl, fx, 0f, -5f, 0.12f, 4.5f, 0.12f);
        gl.glColor3f(0.10f, 0.12f, 0.20f);
        dibujarCaja(gl, fx - 0.30f, 4.5f, -5.30f, 0.72f, 0.10f, 0.72f);
        gl.glDepthMask(false);
        gl.glColor4f(0.15f, 0.40f, 1.00f, 0.40f);
        dibujarCaja(gl, fx - 0.24f, 4.25f, -5.24f, 0.60f, 0.25f, 0.60f);
        gl.glDepthMask(true);
        gl.glColor3f(0.08f, 0.08f, 0.12f);
    }

    // Señal STOP
    gl.glColor3f(0.30f, 0.04f, 0.04f);
    dibujarCaja(gl, 1.0f, 0f, -9f, 0.08f, 3.2f, 0.08f);
    dibujarCaja(gl, 0.85f, 2.8f, -9.12f, 0.36f, 0.36f, 0.05f);
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(1f, 1f, 1f);
    gl.glRasterPos3f(0.86f, 2.88f, -9.08f);
    glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "STOP");
    gl.glEnable(GL2.GL_LIGHTING);
}

    // =========================================================================
    //  EDIFICIO URGENCIAS
    // =========================================================================
    private void dibujarEdificioUrgencias(GL2 gl) {
        float ox = UX, oz = 0f;

        for (int p = 0; p < 2; p++) {
            float yB = p * HP;
            dibujarPisoGenerico(gl, ox, yB, oz, UW, UD, HP,
                new float[]{0.90f, 0.20f, 0.20f}, p, "URGENCIAS");
        }

        // Losa azotea
        float yTop = 2 * HP;
        gl.glColor3f(0.14f, 0.10f, 0.10f);
        dibujarCaja(gl, ox - 0.25f, yTop, oz - 0.25f, UW + 0.5f, 0.22f, UD + 0.5f);
        // Pretil rojo
        gl.glColor3f(0.55f, 0.08f, 0.08f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz - 0.25f, UW + 0.5f, 0.45f, 0.10f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz + UD + 0.15f, UW + 0.5f, 0.45f, 0.10f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz, 0.10f, 0.45f, UD);
        dibujarCaja(gl, ox + UW + 0.15f, yTop + 0.22f, oz, 0.10f, 0.45f, UD);

        // Cruz roja en azotea — con emisión propia
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(0.96f, 0.08f, 0.08f);
        dibujarCaja(gl, ox + 3.8f, yTop + 0.22f, -0.55f, 0.55f, 2.5f, 0.50f);
        dibujarCaja(gl, ox + 2.6f, yTop + 0.90f, -0.55f, 2.90f, 0.55f, 0.50f);
        // Borde brillante
        gl.glColor3f(1.0f, 0.55f, 0.55f);
        dibujarCaja(gl, ox + 3.78f, yTop + 0.20f, -0.57f, 0.59f, 2.54f, 0.04f);
        dibujarCaja(gl, ox + 2.58f, yTop + 0.88f, -0.57f, 2.94f, 0.59f, 0.04f);
        // Halo luminoso
       gl.glDepthMask(false);
       gl.glColor4f(1.0f, 0.10f, 0.10f, 0.18f);
       dibujarCaja(gl, ox + 3.5f, yTop + 0.10f, -0.70f, 1.1f, 2.8f, 0.80f);
       dibujarCaja(gl, ox + 2.3f, yTop + 0.75f, -0.70f, 3.5f, 0.85f, 0.80f);
       gl.glDepthMask(true);
       gl.glEnable(GL2.GL_LIGHTING);

        // ── Letrero URGENCIAS — estructura física empotrada en fachada ────────
gl.glEnable(GL2.GL_LIGHTING);
// Caja base del letrero (acero oscuro)
gl.glColor3f(0.12f, 0.04f, 0.04f);
dibujarCaja(gl, ox + 1.0f, HP * 1.55f, -0.38f, UW - 2.0f, 1.10f, 0.30f);
// Panel interior rojo oscuro
gl.glColor3f(0.30f, 0.02f, 0.02f);
dibujarCaja(gl, ox + 1.1f, HP * 1.58f, -0.36f, UW - 2.2f, 0.95f, 0.18f);
// Tornillos en esquinas
gl.glColor3f(0.22f, 0.22f, 0.28f);
for (float sx : new float[]{ox+1.2f, ox+UW-1.4f}) {
    for (float sy : new float[]{HP*1.60f, HP*1.60f+0.72f}) {
        gl.glPushMatrix();
        gl.glTranslatef(sx, sy, -0.37f);
        glut.glutSolidSphere(0.055, 6, 6);
        gl.glPopMatrix();
    }
}
// Texto empotrado con emisión propia
float[] emR = {0.9f, 0.0f, 0.0f, 1.0f};
gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_EMISSION, emR, 0);
gl.glColor3f(1.0f, 0.20f, 0.20f);
dibujarCaja(gl, ox + 1.15f, HP*1.60f, -0.35f, UW - 2.3f, 0.88f, 0.10f);
float[] sinEm = {0f, 0f, 0f, 1f};
gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_EMISSION, sinEm, 0);
// Texto
gl.glDisable(GL2.GL_LIGHTING);
gl.glColor3f(1.0f, 0.88f, 0.88f);
gl.glRasterPos3f(ox + 2.2f, HP * 1.72f, -0.24f);
glut.glutBitmapString(GLUT.BITMAP_HELVETICA_18, "URGENCIAS 24H");
// Borde neón rojo del letrero
gl.glColor3f(1.0f, 0.10f, 0.10f);
gl.glLineWidth(2.0f);
gl.glBegin(GL2.GL_LINE_LOOP);
gl.glVertex3f(ox + 1.0f,      HP*1.55f,        -0.40f);
gl.glVertex3f(ox + UW - 1.0f, HP*1.55f,        -0.40f);
gl.glVertex3f(ox + UW - 1.0f, HP*1.55f + 1.10f,-0.40f);
gl.glVertex3f(ox + 1.0f,      HP*1.55f + 1.10f,-0.40f);
gl.glEnd();
gl.glLineWidth(1f);
// Halo rojo
gl.glDepthMask(false);
gl.glColor4f(1.0f, 0.05f, 0.05f, 0.12f);
dibujarCaja(gl, ox + 0.8f, HP*1.48f, -0.55f, UW - 1.6f, 1.30f, 0.45f);
gl.glDepthMask(true);
gl.glEnable(GL2.GL_LIGHTING);

        // Marquesina urgencias
        gl.glColor3f(0.45f, 0.05f, 0.05f);
        dibujarCaja(gl, ox + 1.2f, 3.3f, -3.2f, 6.6f, 0.18f, 3.2f);
        // Soportes marquesina
        gl.glColor3f(0.22f, 0.22f, 0.30f);
        for (float sx : new float[]{ox + 1.8f, ox + 4.5f, ox + 7.2f}) {
            dibujarCaja(gl, sx, 0f, -3.0f, 0.14f, 3.3f, 0.14f);
        }

        // Rampa ambulancias (escalonada)
        gl.glColor3f(0.12f, 0.12f, 0.18f);
        for (int s = 0; s < 6; s++)
            dibujarCaja(gl, ox + 2.0f, s * 0.09f, -5.8f + s * 0.65f, 5.0f, 0.09f, 0.60f);

        // Ambulancias estacionadas
        dibujarAmbulancia(gl, ox + 1.5f, 0f, -10.0f, false);
        dibujarAmbulancia(gl, ox + 4.8f, 0f, -10.0f, true);

        // Luz giratoria emergencia (esfera roja pulsante)
        float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;
        float pulso = 0.5f + 0.5f * (float)Math.sin(t * 4.0f);
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(0.9f + 0.1f * pulso, 0.10f, 0.10f);
        gl.glPushMatrix();
        gl.glTranslatef(ox + 4.5f, yTop + 3.2f, -0.3f);
        glut.glutSolidSphere(0.30 + 0.05 * pulso, 14, 14);
        gl.glPopMatrix();
        // Halo
        gl.glDepthMask(false);
        gl.glColor4f(1.0f, 0.10f, 0.10f, 0.15f * pulso);
        gl.glPushMatrix();
        gl.glTranslatef(ox + 4.5f, yTop + 3.2f, -0.3f);
        glut.glutSolidSphere(0.80, 14, 14);
        gl.glPopMatrix();
        gl.glDepthMask(true);
        gl.glEnable(GL2.GL_LIGHTING);

        // Farola urgencias
        gl.glColor3f(0.20f, 0.20f, 0.28f);
        dibujarCaja(gl, ox + 0.5f, 0f, -6.5f, 0.14f, 4.0f, 0.14f);
        gl.glColor3f(0.28f, 0.20f, 0.14f);
        dibujarCaja(gl, ox + 0.2f, 4.0f, -6.8f, 0.80f, 0.10f, 0.80f);
        gl.glDepthMask(false);
        gl.glColor4f(1.0f, 0.80f, 0.45f, 0.50f);
        dibujarCaja(gl, ox + 0.25f, 3.75f, -6.75f, 0.70f, 0.25f, 0.70f);
        gl.glDepthMask(true);
    }

    // ── Ambulancia ────────────────────────────────────────────────────────────
    private void dibujarAmbulancia(GL2 gl, float x, float y, float z, boolean mirror) {
        gl.glEnable(GL2.GL_LIGHTING);
        // Carrocería
        gl.glColor3f(0.88f, 0.88f, 0.90f);
        dibujarCaja(gl, x, y + 0.30f, z, 2.6f, 1.1f, 1.4f);
        // Cabina (más alta)
        gl.glColor3f(0.82f, 0.82f, 0.85f);
        dibujarCaja(gl, x, y + 0.30f, z, 1.1f, 1.5f, 1.4f);
        // Franja roja
        gl.glColor3f(0.85f, 0.08f, 0.08f);
        dibujarCaja(gl, x, y + 0.85f, z - 0.02f, 2.6f, 0.25f, 0.04f);
        // Ruedas
        gl.glColor3f(0.12f, 0.12f, 0.12f);
        dibujarCaja(gl, x + 0.2f, y, z + 0.02f, 0.5f, 0.30f, 0.18f);
        dibujarCaja(gl, x + 1.9f, y, z + 0.02f, 0.5f, 0.30f, 0.18f);
        dibujarCaja(gl, x + 0.2f, y, z + 1.20f, 0.5f, 0.30f, 0.18f);
        dibujarCaja(gl, x + 1.9f, y, z + 1.20f, 0.5f, 0.30f, 0.18f);
        // Cruz roja lateral
        gl.glColor3f(0.88f, 0.06f, 0.06f);
        dibujarCaja(gl, x + 1.5f, y + 0.65f, z - 0.03f, 0.55f, 0.14f, 0.04f);
        dibujarCaja(gl, x + 1.72f, y + 0.45f, z - 0.03f, 0.14f, 0.54f, 0.04f);
        // Luces frontales
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(0.90f, 0.90f, 0.50f);
        dibujarCaja(gl, x, y + 0.50f, z + 0.15f, 0.08f, 0.18f, 0.10f);
        dibujarCaja(gl, x, y + 0.50f, z + 1.15f, 0.08f, 0.18f, 0.10f);
        gl.glEnable(GL2.GL_LIGHTING);
    }

    // =========================================================================
    //  TORRE LABORATORIOS
    // =========================================================================
    private void dibujarTorreLaboratorios(GL2 gl) {
        float ox = LX, oz = 0f;

        for (int p = 0; p < 3; p++) {
            float yB = p * HP;
            dibujarPisoGenerico(gl, ox, yB, oz, LW, LD, HP,
                new float[]{0.20f, 0.80f, 0.35f}, p, "LABS");
        }

        // Losa azotea + pretil verde
        float yTop = 3 * HP;
        gl.glColor3f(0.10f, 0.14f, 0.10f);
        dibujarCaja(gl, ox - 0.25f, yTop, oz - 0.25f, LW + 0.5f, 0.22f, LD + 0.5f);
        gl.glColor3f(0.08f, 0.32f, 0.12f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz - 0.25f, LW + 0.5f, 0.45f, 0.10f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz + LD + 0.15f, LW + 0.5f, 0.45f, 0.10f);
        dibujarCaja(gl, ox - 0.25f, yTop + 0.22f, oz, 0.10f, 0.45f, LD);
        dibujarCaja(gl, ox + LW + 0.15f, yTop + 0.22f, oz, 0.10f, 0.45f, LD);

        // ── Letrero LABORATORIOS — estructura física en fachada ───────────────
gl.glEnable(GL2.GL_LIGHTING);
// Caja base metálica
gl.glColor3f(0.04f, 0.12f, 0.06f);
dibujarCaja(gl, ox + 0.5f, yTop + 0.22f, -0.40f, LW - 1.0f, 1.05f, 0.28f);
// Panel interior verde oscuro
gl.glColor3f(0.05f, 0.22f, 0.08f);
dibujarCaja(gl, ox + 0.65f, yTop + 0.26f, -0.38f, LW - 1.3f, 0.88f, 0.16f);
// Tornillos
gl.glColor3f(0.20f, 0.22f, 0.20f);
for (float sx : new float[]{ox+0.75f, ox+LW-0.85f}) {
    for (float sy : new float[]{yTop+0.32f, yTop+0.32f+0.65f}) {
        gl.glPushMatrix();
        gl.glTranslatef(sx, sy, -0.39f);
        glut.glutSolidSphere(0.050, 6, 6);
        gl.glPopMatrix();
    }
}
// Panel emisivo verde
float[] emG = {0.0f, 0.5f, 0.1f, 1.0f};
gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_EMISSION, emG, 0);
gl.glColor3f(0.08f, 0.55f, 0.18f);
dibujarCaja(gl, ox + 0.70f, yTop + 0.28f, -0.37f, LW - 1.4f, 0.82f, 0.08f);
float[] sinEm = {0f, 0f, 0f, 1f};
gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_EMISSION, sinEm, 0);
// Texto
gl.glDisable(GL2.GL_LIGHTING);
gl.glColor3f(0.75f, 1.0f, 0.80f);
gl.glRasterPos3f(ox + 1.4f, yTop + 0.60f, -0.28f);
glut.glutBitmapString(GLUT.BITMAP_HELVETICA_18, "LABORATORIOS");
// Borde neón verde
gl.glColor3f(0.10f, 0.90f, 0.30f);
gl.glLineWidth(2.0f);
gl.glBegin(GL2.GL_LINE_LOOP);
gl.glVertex3f(ox + 0.5f,      yTop + 0.22f,        -0.42f);
gl.glVertex3f(ox + LW - 0.5f, yTop + 0.22f,        -0.42f);
gl.glVertex3f(ox + LW - 0.5f, yTop + 0.22f + 1.05f,-0.42f);
gl.glVertex3f(ox + 0.5f,      yTop + 0.22f + 1.05f,-0.42f);
gl.glEnd();
gl.glLineWidth(1f);
// Halo verde
gl.glDepthMask(false);
gl.glColor4f(0.05f, 0.90f, 0.20f, 0.10f);
dibujarCaja(gl, ox + 0.3f, yTop + 0.10f, -0.58f, LW - 0.6f, 1.25f, 0.44f);
gl.glDepthMask(true);
gl.glEnable(GL2.GL_LIGHTING);

        // Símbolo laboratorio (tubos de ensayo)
        gl.glColor3f(0.18f, 0.70f, 0.30f);
        dibujarCaja(gl, ox + 3.2f, yTop + 0.22f, 0.8f, 0.28f, 2.8f, 0.28f);
        dibujarCaja(gl, ox + 4.2f, yTop + 0.22f, 0.8f, 0.28f, 2.2f, 0.28f);
        dibujarCaja(gl, ox + 5.2f, yTop + 0.22f, 0.8f, 0.28f, 2.5f, 0.28f);
        // Líquido coloreado (bases)
        gl.glColor3f(0.12f, 0.45f, 0.22f);
        dibujarCaja(gl, ox + 3.2f, yTop + 0.22f, 0.8f, 0.28f, 0.70f, 0.28f);
        gl.glColor3f(0.50f, 0.18f, 0.10f);
        dibujarCaja(gl, ox + 4.2f, yTop + 0.22f, 0.8f, 0.28f, 0.55f, 0.28f);
        gl.glColor3f(0.10f, 0.22f, 0.55f);
        dibujarCaja(gl, ox + 5.2f, yTop + 0.22f, 0.8f, 0.28f, 0.62f, 0.28f);
        // Soporte tubos
        gl.glColor3f(0.22f, 0.22f, 0.28f);
        dibujarCaja(gl, ox + 3.0f, yTop + 0.22f, 0.7f, 2.7f, 0.12f, 0.48f);

        // Marquesina entrada labs
        gl.glColor3f(0.10f, 0.22f, 0.12f);
        dibujarCaja(gl, ox + 1.8f, 3.5f, -3.0f, 4.4f, 0.18f, 3.0f);
        gl.glColor3f(0.14f, 0.28f, 0.18f);
        dibujarCaja(gl, ox + 2.0f, 0f, -2.8f, 0.14f, 3.5f, 0.14f);
        dibujarCaja(gl, ox + 5.8f, 0f, -2.8f, 0.14f, 3.5f, 0.14f);

        // Unidades A/C azotea
        gl.glColor3f(0.22f, 0.28f, 0.22f);
        for (float acx = ox + 0.5f; acx < ox + 5f; acx += 1.6f) {
            dibujarCaja(gl, acx, yTop + 0.22f, 4.5f, 1.2f, 0.65f, 0.85f);
            gl.glColor3f(0.28f, 0.36f, 0.28f);
            dibujarCaja(gl, acx + 0.05f, yTop + 0.22f, 4.56f, 1.1f, 0.60f, 0.06f);
            gl.glColor3f(0.22f, 0.28f, 0.22f);
        }
    }

    // =========================================================================
    //  PUENTES INTER-EDIFICIO
    // =========================================================================
    private void dibujarPuentes(GL2 gl) {

    // ── Puente Urgencias → Principal (Piso 1) ────────────────────────────
    float yP1   = 1 * HP + HP * 0.35f;
    float pLen1 = -UX; // longitud del puente
    float pX1   = UX + UW;

    // Suelo del puente — acero oscuro con rejilla
    gl.glEnable(GL2.GL_LIGHTING);
    gl.glColor3f(0.08f, 0.08f, 0.14f);
    dibujarCaja(gl, pX1, yP1, 1.8f, pLen1, 0.16f, 2.4f);
    // Rejilla metálica en el suelo
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.12f, 0.12f, 0.22f);
    gl.glLineWidth(0.6f);
    gl.glBegin(GL2.GL_LINES);
    for (float px = pX1; px <= 0f; px += 0.5f) {
        gl.glVertex3f(px, yP1 + 0.17f, 1.8f);
        gl.glVertex3f(px, yP1 + 0.17f, 4.2f);
    }
    for (float pz = 1.8f; pz <= 4.2f; pz += 0.5f) {
        gl.glVertex3f(pX1, yP1 + 0.17f, pz);
        gl.glVertex3f(0f,  yP1 + 0.17f, pz);
    }
    gl.glEnd();
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Vigas laterales estructurales
    gl.glColor3f(0.10f, 0.10f, 0.18f);
    dibujarCaja(gl, pX1, yP1, 1.72f, pLen1, 0.90f, 0.16f);
    dibujarCaja(gl, pX1, yP1, 4.12f, pLen1, 0.90f, 0.16f);

    // Celosía — arcos diagonales en las vigas
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.16f, 0.18f, 0.32f);
    gl.glLineWidth(1.5f);
    for (float px = pX1; px < -0.5f; px += 1.2f) {
        // Diagonal frontal
        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(px,        yP1 + 0.16f, 1.72f);
        gl.glVertex3f(px + 1.2f, yP1 + 0.90f, 1.72f);
        gl.glVertex3f(px + 1.2f, yP1 + 0.16f, 1.72f);
        gl.glVertex3f(px,        yP1 + 0.90f, 1.72f);
        // Diagonal trasera
        gl.glVertex3f(px,        yP1 + 0.16f, 4.28f);
        gl.glVertex3f(px + 1.2f, yP1 + 0.90f, 4.28f);
        gl.glVertex3f(px + 1.2f, yP1 + 0.16f, 4.28f);
        gl.glVertex3f(px,        yP1 + 0.90f, 4.28f);
        gl.glEnd();
    }
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Techo del puente (vidrio rojo translúcido)
    gl.glDepthMask(false);
    gl.glColor4f(0.55f, 0.05f, 0.05f, 0.12f);
    dibujarCaja(gl, pX1, yP1 + 0.90f, 1.72f, pLen1, 0.12f, 2.56f);
    gl.glDepthMask(true);

    // Líneas neón rojas en el techo
    gl.glDisable(GL2.GL_LIGHTING);
    float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;
    float pulso1 = 0.6f + 0.4f * (float)Math.sin(t * 2.0f);
    gl.glColor3f(0.90f * pulso1, 0.05f, 0.05f);
    gl.glLineWidth(2.0f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(pX1, yP1 + 0.92f, 1.72f);
    gl.glVertex3f(0f,  yP1 + 0.92f, 1.72f);
    gl.glVertex3f(pX1, yP1 + 0.92f, 4.28f);
    gl.glVertex3f(0f,  yP1 + 0.92f, 4.28f);
    gl.glEnd();
    gl.glLineWidth(1f);

    // Carril robot neón amarillo
    gl.glColor3f(0.70f * pulso1, 0.60f * pulso1, 0.05f);
    gl.glLineWidth(2.5f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(pX1, yP1 + 0.18f, 2.9f);
    gl.glVertex3f(0f,  yP1 + 0.18f, 2.9f);
    gl.glEnd();
    gl.glLineWidth(1f);
    // Puntos punteados del carril
    gl.glColor3f(0.55f, 0.48f, 0.05f);
    for (float px = pX1 + 0.1f; px < -0.1f; px += 0.7f)
        dibujarCaja(gl, px, yP1 + 0.19f, 2.84f, 0.35f, 0.02f, 0.12f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Pilares de soporte del puente
    gl.glColor3f(0.09f, 0.09f, 0.15f);
    float midX1 = pX1 + pLen1 / 2f;
    dibujarCaja(gl, midX1 - 0.10f, 0f, 1.72f, 0.20f, yP1, 0.20f);
    dibujarCaja(gl, midX1 - 0.10f, 0f, 4.08f, 0.20f, yP1, 0.20f);
    // Base de los pilares
    gl.glColor3f(0.12f, 0.12f, 0.20f);
    dibujarCaja(gl, midX1 - 0.25f, 0f, 1.57f, 0.50f, 0.20f, 0.50f);
    dibujarCaja(gl, midX1 - 0.25f, 0f, 3.93f, 0.50f, 0.20f, 0.50f);

    // ── Puente Principal → Labs (Piso 2) ────────────────────────────────
    float yP2   = 2 * HP + HP * 0.35f;
    float pLen2 = LX - EW;
    float pX2   = EW;

    // Suelo
    gl.glColor3f(0.06f, 0.10f, 0.08f);
    dibujarCaja(gl, pX2, yP2, 1.8f, pLen2, 0.16f, 2.4f);
    // Rejilla
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.10f, 0.16f, 0.12f);
    gl.glLineWidth(0.6f);
    gl.glBegin(GL2.GL_LINES);
    for (float px = pX2; px <= LX; px += 0.5f) {
        gl.glVertex3f(px, yP2 + 0.17f, 1.8f);
        gl.glVertex3f(px, yP2 + 0.17f, 4.2f);
    }
    for (float pz = 1.8f; pz <= 4.2f; pz += 0.5f) {
        gl.glVertex3f(pX2, yP2 + 0.17f, pz);
        gl.glVertex3f(LX,  yP2 + 0.17f, pz);
    }
    gl.glEnd();
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Vigas laterales
    gl.glColor3f(0.07f, 0.12f, 0.09f);
    dibujarCaja(gl, pX2, yP2, 1.72f, pLen2, 0.90f, 0.16f);
    dibujarCaja(gl, pX2, yP2, 4.12f, pLen2, 0.90f, 0.16f);

    // Celosía verde
    gl.glDisable(GL2.GL_LIGHTING);
    gl.glColor3f(0.12f, 0.22f, 0.14f);
    gl.glLineWidth(1.5f);
    for (float px = pX2; px < LX - 0.5f; px += 1.2f) {
        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(px,        yP2 + 0.16f, 1.72f);
        gl.glVertex3f(px + 1.2f, yP2 + 0.90f, 1.72f);
        gl.glVertex3f(px + 1.2f, yP2 + 0.16f, 1.72f);
        gl.glVertex3f(px,        yP2 + 0.90f, 1.72f);
        gl.glVertex3f(px,        yP2 + 0.16f, 4.28f);
        gl.glVertex3f(px + 1.2f, yP2 + 0.90f, 4.28f);
        gl.glVertex3f(px + 1.2f, yP2 + 0.16f, 4.28f);
        gl.glVertex3f(px,        yP2 + 0.90f, 4.28f);
        gl.glEnd();
    }
    gl.glLineWidth(1f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Techo vidrio verde
    gl.glDepthMask(false);
    gl.glColor4f(0.05f, 0.55f, 0.15f, 0.12f);
    dibujarCaja(gl, pX2, yP2 + 0.90f, 1.72f, pLen2, 0.12f, 2.56f);
    gl.glDepthMask(true);

    // Líneas neón verdes
    gl.glDisable(GL2.GL_LIGHTING);
    float pulso2 = 0.6f + 0.4f * (float)Math.sin(t * 2.0f + 1.5f);
    gl.glColor3f(0.05f, 0.90f * pulso2, 0.20f);
    gl.glLineWidth(2.0f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(pX2, yP2 + 0.92f, 1.72f);
    gl.glVertex3f(LX,  yP2 + 0.92f, 1.72f);
    gl.glVertex3f(pX2, yP2 + 0.92f, 4.28f);
    gl.glVertex3f(LX,  yP2 + 0.92f, 4.28f);
    gl.glEnd();
    gl.glLineWidth(1f);

    // Carril robot
    gl.glColor3f(0.70f * pulso2, 0.60f * pulso2, 0.05f);
    gl.glLineWidth(2.5f);
    gl.glBegin(GL2.GL_LINES);
    gl.glVertex3f(pX2, yP2 + 0.18f, 2.9f);
    gl.glVertex3f(LX,  yP2 + 0.18f, 2.9f);
    gl.glEnd();
    gl.glLineWidth(1f);
    gl.glColor3f(0.55f, 0.48f, 0.05f);
    for (float px = pX2 + 0.1f; px < LX - 0.1f; px += 0.7f)
        dibujarCaja(gl, px, yP2 + 0.19f, 2.84f, 0.35f, 0.02f, 0.12f);
    gl.glEnable(GL2.GL_LIGHTING);

    // Pilares puente 2
    gl.glColor3f(0.07f, 0.10f, 0.08f);
    float midX2 = pX2 + pLen2 / 2f;
    dibujarCaja(gl, midX2 - 0.10f, 0f, 1.72f, 0.20f, yP2, 0.20f);
    dibujarCaja(gl, midX2 - 0.10f, 0f, 4.08f, 0.20f, yP2, 0.20f);
    gl.glColor3f(0.10f, 0.14f, 0.11f);
    dibujarCaja(gl, midX2 - 0.25f, 0f, 1.57f, 0.50f, 0.20f, 0.50f);
    dibujarCaja(gl, midX2 - 0.25f, 0f, 3.93f, 0.50f, 0.20f, 0.50f);
}

    // =========================================================================
    //  EXTERIOR — jardín, cafetería, mobiliario urbano
    // =========================================================================
    private void dibujarExterior(GL2 gl) {
        gl.glEnable(GL2.GL_LIGHTING);

        // ── Jardín terapéutico ──
        // Borde del jardín (bordillo)
        gl.glColor3f(0.16f, 0.16f, 0.22f);
        dibujarCaja(gl, -0.5f, 0.05f, 5.9f, 12f, 0.12f, 0.14f);
        dibujarCaja(gl, -0.5f, 0.05f, 13.9f, 12f, 0.12f, 0.14f);
        dibujarCaja(gl, -0.5f, 0.05f, 6.04f, 0.14f, 0.12f, 7.86f);
        dibujarCaja(gl, 11.5f, 0.05f, 6.04f, 0.14f, 0.12f, 7.86f);

        // Sendero interior del jardín (en S)
        gl.glColor3f(0.15f, 0.15f, 0.20f);
        dibujarCaja(gl, 1.5f, 0.09f, 6.2f, 2.0f, 0.04f, 3.5f);
        dibujarCaja(gl, 3.5f, 0.09f, 9.0f, 4.0f, 0.04f, 1.2f);
        dibujarCaja(gl, 6.0f, 0.09f, 8.0f, 2.0f, 0.04f, 3.5f);

        // Árboles (más elaborados: tronco + copa en capas)
        float[][] arboles = {
            {0.8f,7.5f},{2.5f,12.5f},{5.0f,13.0f},{8.5f,12.5f},{10.5f,7.5f},
            {3.5f,7.0f},{7.5f,7.0f},{1.5f,10.0f},{9.5f,10.5f}
        };
        for (float[] a : arboles) {
            // Tronco
            gl.glColor3f(0.16f, 0.09f, 0.04f);
            dibujarCaja(gl, a[0]-0.13f, 0.09f, a[1]-0.13f, 0.26f, 1.4f, 0.26f);
            // Copa inferior (ancha)
            gl.glColor3f(0.07f, 0.26f, 0.09f);
            dibujarCaja(gl, a[0]-0.75f, 1.20f, a[1]-0.75f, 1.50f, 0.85f, 1.50f);
            // Copa media
            gl.glColor3f(0.08f, 0.30f, 0.11f);
            dibujarCaja(gl, a[0]-0.55f, 1.85f, a[1]-0.55f, 1.10f, 0.75f, 1.10f);
            // Copa superior (punta)
            gl.glColor3f(0.10f, 0.34f, 0.13f);
            dibujarCaja(gl, a[0]-0.32f, 2.42f, a[1]-0.32f, 0.64f, 0.65f, 0.64f);
        }

        // Bancas (más detalladas)
        float[][] bancas = {{1.0f,8.5f},{9.0f,8.5f},{2.5f,10.5f},{7.5f,10.5f},{5.0f,7.5f}};
        for (float[] b : bancas) {
            // Asiento
            gl.glColor3f(0.26f, 0.16f, 0.07f);
            dibujarCaja(gl, b[0], 0.38f, b[1], 1.6f, 0.08f, 0.50f);
            // Patas
            gl.glColor3f(0.20f, 0.20f, 0.26f);
            dibujarCaja(gl, b[0] + 0.10f, 0.06f, b[1] + 0.05f, 0.12f, 0.32f, 0.12f);
            dibujarCaja(gl, b[0] + 1.38f, 0.06f, b[1] + 0.05f, 0.12f, 0.32f, 0.12f);
            dibujarCaja(gl, b[0] + 0.10f, 0.06f, b[1] + 0.33f, 0.12f, 0.32f, 0.12f);
            dibujarCaja(gl, b[0] + 1.38f, 0.06f, b[1] + 0.33f, 0.12f, 0.32f, 0.12f);
            // Respaldo
            gl.glColor3f(0.26f, 0.16f, 0.07f);
            dibujarCaja(gl, b[0], 0.66f, b[1] + 0.38f, 1.6f, 0.06f, 0.08f);
            dibujarCaja(gl, b[0], 0.52f, b[1] + 0.38f, 1.6f, 0.06f, 0.08f);
        }

        // Fuente central (más elaborada)
        gl.glColor3f(0.10f, 0.14f, 0.26f);
        dibujarCaja(gl, 4.0f, 0.06f, 9.0f, 3.0f, 0.45f, 3.0f);
        gl.glColor3f(0.07f, 0.20f, 0.40f);
        dibujarCaja(gl, 4.35f, 0.51f, 9.35f, 2.30f, 0.12f, 2.30f);
        // Pedestal
        gl.glColor3f(0.14f, 0.18f, 0.30f);
        dibujarCaja(gl, 5.30f, 0.51f, 10.20f, 0.40f, 0.80f, 0.40f);
        // Chorro (columna semitransparente)
        gl.glDepthMask(false);
        gl.glColor4f(0.28f, 0.60f, 1.0f, 0.50f);
        dibujarCaja(gl, 5.44f, 1.31f, 10.34f, 0.12f, 1.10f, 0.12f);
        // Salpicadura (disco horizontal)
        gl.glColor4f(0.25f, 0.55f, 0.90f, 0.35f);
        dibujarCaja(gl, 5.10f, 1.38f, 10.00f, 0.80f, 0.06f, 0.80f);
        gl.glDepthMask(true);
        // Monedas en el fondo (puntos metálicos)
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(0.55f, 0.45f, 0.10f);
        for (float mc = 0; mc < 6; mc++) {
            float ang = mc * 1.05f;
            float r = 0.5f + (mc % 3) * 0.3f;
            dibujarCaja(gl, 5.50f + r*(float)Math.cos(ang) - 0.06f, 0.53f,
                         10.50f + r*(float)Math.sin(ang) - 0.06f, 0.12f, 0.02f, 0.12f);
        }
        gl.glEnable(GL2.GL_LIGHTING);

        // ── Cafetería ──
        gl.glColor3f(0.20f, 0.15f, 0.10f);
        dibujarCaja(gl, 3.0f, 0f, 14.5f, 5.5f, 3.2f, 5.0f);
        // Techo con voladizo
        gl.glColor3f(0.38f, 0.18f, 0.06f);
        dibujarCaja(gl, 2.6f, 3.2f, 14.2f, 6.3f, 0.50f, 5.6f);
        // Detalle techo (vigas visibles)
        gl.glColor3f(0.30f, 0.14f, 0.04f);
        for (float vx = 3.2f; vx < 8.0f; vx += 1.2f)
            dibujarCaja(gl, vx, 3.2f, 14.2f, 0.18f, 0.50f, 5.6f);
        // Letrero cafetería
        gl.glColor3f(0.32f, 0.16f, 0.04f);
        dibujarCaja(gl, 3.2f, 2.5f, 14.45f, 5.1f, 0.70f, 0.18f);
        gl.glDisable(GL2.GL_LIGHTING);
        gl.glColor3f(1.0f, 0.80f, 0.48f);
        gl.glRasterPos3f(3.5f, 2.72f, 14.63f);
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_12, "CAFETERIA");
        gl.glEnable(GL2.GL_LIGHTING);
        // Halo letrero cafetería
        gl.glDepthMask(false);
        gl.glColor4f(1.0f, 0.70f, 0.25f, 0.08f);
        dibujarCaja(gl, 3.0f, 2.3f, 14.4f, 5.5f, 1.0f, 0.40f);
        gl.glDepthMask(true);
        // Terraza exterior cafetería
        gl.glColor3f(0.16f, 0.13f, 0.09f);
        dibujarCaja(gl, 3.0f, 0.04f, 13.0f, 5.5f, 0.07f, 1.4f);
        // Mesas terraza
        for (float mx = 3.5f; mx < 8.0f; mx += 2.2f) {
            // Tablero
            gl.glColor3f(0.28f, 0.22f, 0.13f);
            dibujarCaja(gl, mx, 0.65f, 13.2f, 0.90f, 0.07f, 0.90f);
            // Pata central
            gl.glColor3f(0.22f, 0.18f, 0.10f);
            dibujarCaja(gl, mx + 0.41f, 0.07f, 13.61f, 0.08f, 0.58f, 0.08f);
            // Sillas (2 por mesa)
            gl.glColor3f(0.18f, 0.13f, 0.07f);
            dibujarCaja(gl, mx - 0.5f, 0.40f, 13.35f, 0.40f, 0.06f, 0.40f);
            dibujarCaja(gl, mx + 1.0f, 0.40f, 13.35f, 0.40f, 0.06f, 0.40f);
        }
        // Ventana cafetería (vidrio)
        gl.glDepthMask(false);
        gl.glColor4f(0.40f, 0.32f, 0.18f, 0.22f);
        dibujarCaja(gl, 3.1f, 0.60f, 14.44f, 5.3f, 2.0f, 0.06f);
        gl.glDepthMask(true);

        // ── Farolas del jardín ──
        float[][] fJardin = {{0.5f,9.0f},{11.0f,9.0f},{5.5f,6.5f}};
        for (float[] fj : fJardin) {
            gl.glColor3f(0.20f, 0.20f, 0.28f);
            dibujarCaja(gl, fj[0], 0f, fj[1], 0.12f, 3.8f, 0.12f);
            gl.glColor3f(0.30f, 0.26f, 0.14f);
            dibujarCaja(gl, fj[0]-0.28f, 3.8f, fj[1]-0.28f, 0.68f, 0.10f, 0.68f);
            gl.glDepthMask(false);
            gl.glColor4f(1.0f, 0.85f, 0.50f, 0.45f);
            dibujarCaja(gl, fj[0]-0.22f, 3.55f, fj[1]-0.22f, 0.56f, 0.25f, 0.56f);
            gl.glDepthMask(true);
        }
    }

    // =========================================================================
    //  NODOS
    // =========================================================================
    private void dibujarNodos(GL2 gl) {
    List<Nodo> nodos = grafo.getNodos();
    for (int i = 0; i < nodos.size(); i++) {
        Nodo nd     = nodos.get(i);
        int  ord    = Math.min(nd.tipo.ordinal(), COLORES.length - 1);
        float[] col = COLORES[ord];

        boolean esOrigen  = (i == nodoOrigen);
        boolean esDestino = (i == nodoDestino);
        boolean enRuta    = ruta != null && ruta.contains(i);

        float[] c = esOrigen  ? new float[]{0.10f, 0.92f, 0.48f}
                  : esDestino ? new float[]{0.96f, 0.14f, 0.14f}
                  : enRuta    ? new float[]{0.97f, 0.74f, 0.06f}
                  :             col;

        float x = nd.x, y = nd.y, z = nd.z;
        float rw = 1.80f; // ancho medio de la habitación
        float rh = 2.40f; // alto
        float rd = 1.50f; // profundidad media

        // ── Halo pulsante si está en ruta ──────────────────────────────
        if (enRuta || esOrigen || esDestino) {
            float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;
            float pulso = 0.5f + 0.5f * (float)Math.sin(t * 3.0f);
            gl.glDepthMask(false);
            gl.glColor4f(c[0], c[1], c[2], 0.18f * pulso);
            dibujarCaja(gl, x-rw-0.18f, y-0.05f, z-rd-0.18f,
                        (rw+0.18f)*2, rh+0.30f, (rd+0.18f)*2);
            gl.glDepthMask(true);
        }

        // ── Suelo de la habitación ──────────────────────────────────────
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glColor3f(c[0]*0.35f, c[1]*0.35f, c[2]*0.35f);
        dibujarCaja(gl, x-rw, y, z-rd, rw*2, 0.06f, rd*2);

        // Paredes y techo solo si está en ruta
        if (enRuta || esOrigen || esDestino) {
        gl.glDepthMask(false);
        gl.glColor4f(c[0]*0.50f, c[1]*0.50f, c[2]*0.50f, 0.18f);
        dibujarCaja(gl, x-rw, y, z-rd, 0.05f, rh, rd*2);
        dibujarCaja(gl, x+rw-0.05f, y, z-rd, 0.05f, rh, rd*2);
        dibujarCaja(gl, x-rw, y, z+rd-0.05f, rw*2, rh, 0.05f);
        gl.glColor4f(c[0]*0.40f, c[1]*0.40f, c[2]*0.40f, 0.15f);
        dibujarCaja(gl, x-rw, y+rh-0.05f, z-rd, rw*2, 0.05f, rd*2);
        gl.glDepthMask(true);}

        // ── Franja de color en borde del techo (identificador de zona) ──
        gl.glColor3f(c[0], c[1], c[2]);
        dibujarCaja(gl, x-rw, y+rh-0.06f, z-rd-0.02f, rw*2, 0.08f, 0.04f);
        dibujarCaja(gl, x-rw-0.02f, y+rh-0.06f, z-rd, 0.04f, 0.08f, rd*2);
        dibujarCaja(gl, x+rw-0.02f, y+rh-0.06f, z-rd, 0.04f, 0.08f, rd*2);

        // ── Ventana interior (pared frontal con vidrio) ─────────────────
        // Marco
        gl.glColor3f(0.35f, 0.35f, 0.45f);
        dibujarCaja(gl, x-rw*0.45f, y+rh*0.35f, z-rd-0.02f,
                    rw*0.90f, rh*0.42f, 0.05f);
        // Vidrio
        gl.glDepthMask(false);
        gl.glColor4f(c[0]*0.55f, c[1]*0.55f, c[2]*0.75f, 0.28f);
        dibujarCaja(gl, x-rw*0.38f, y+rh*0.38f, z-rd-0.01f,
                    rw*0.76f, rh*0.36f, 0.03f);
        // Reflejo en vidrio
        gl.glColor4f(0.85f, 0.90f, 1.00f, 0.10f);
        dibujarCaja(gl, x-rw*0.36f, y+rh*0.55f, z-rd,
                    rw*0.22f, rh*0.14f, 0.02f);
        gl.glDepthMask(true);
        // Cruceta de ventana
        gl.glColor3f(0.30f, 0.30f, 0.40f);
        dibujarCaja(gl, x-rw*0.38f, y+rh*0.55f, z-rd-0.02f,
                    rw*0.76f, 0.03f, 0.04f);
        dibujarCaja(gl, x-0.015f, y+rh*0.38f, z-rd-0.02f,
                    0.03f, rh*0.36f, 0.04f);

        // ── Muebles según tipo de zona ──────────────────────────────────
        gl.glEnable(GL2.GL_LIGHTING);
        switch (nd.tipo) {
            case EMERGENCIAS:
            case UCI:
            case CIRUGIA:
                // Camilla
                gl.glColor3f(0.88f, 0.88f, 0.92f);
                dibujarCaja(gl, x-rw*0.55f, y+0.06f, z-rd*0.20f,
                            rw*1.10f, 0.18f, rd*0.70f);
                // Colchón
                gl.glColor3f(0.75f, 0.85f, 0.95f);
                dibujarCaja(gl, x-rw*0.52f, y+0.24f, z-rd*0.18f,
                            rw*1.04f, 0.10f, rd*0.66f);
                // Almohada
                gl.glColor3f(0.95f, 0.95f, 0.98f);
                dibujarCaja(gl, x+rw*0.20f, y+0.34f, z-rd*0.15f,
                            rw*0.30f, 0.08f, rd*0.35f);
                // Patas camilla
                gl.glColor3f(0.55f, 0.55f, 0.62f);
                dibujarCaja(gl, x-rw*0.52f, y+0.06f, z-rd*0.16f,
                            0.06f, 0.18f, 0.06f);
                dibujarCaja(gl, x+rw*0.46f, y+0.06f, z-rd*0.16f,
                            0.06f, 0.18f, 0.06f);
                dibujarCaja(gl, x-rw*0.52f, y+0.06f, z+rd*0.44f,
                            0.06f, 0.18f, 0.06f);
                dibujarCaja(gl, x+rw*0.46f, y+0.06f, z+rd*0.44f,
                            0.06f, 0.18f, 0.06f);
                // Monitor (pantalla)
                gl.glColor3f(0.12f, 0.12f, 0.18f);
                dibujarCaja(gl, x-rw*0.75f, y+0.55f, z-rd*0.55f,
                            0.30f, 0.55f, 0.08f);
                gl.glColor3f(0.08f, 0.55f, 0.88f);
                dibujarCaja(gl, x-rw*0.73f, y+0.60f, z-rd*0.54f,
                            0.26f, 0.44f, 0.04f);
                // Pie del monitor
                gl.glColor3f(0.20f, 0.20f, 0.26f);
                dibujarCaja(gl, x-rw*0.68f, y+0.06f, z-rd*0.56f,
                            0.16f, 0.50f, 0.06f);
                // Cruz médica en pared
                gl.glDisable(GL2.GL_LIGHTING);
                gl.glColor3f(c[0], c[1], c[2]);
                dibujarCaja(gl, x-0.04f, y+rh*0.55f, z+rd-0.06f,
                            0.08f, 0.30f, 0.06f);
                dibujarCaja(gl, x-0.15f, y+rh*0.65f, z+rd-0.06f,
                            0.30f, 0.08f, 0.06f);
                gl.glEnable(GL2.GL_LIGHTING);
                break;

            case FARMACIA:
            case LABORATORIO:
                // Mostrador
                gl.glColor3f(0.22f, 0.28f, 0.35f);
                dibujarCaja(gl, x-rw*0.80f, y+0.06f, z+rd*0.10f,
                            rw*1.60f, 0.55f, rd*0.28f);
                // Frente del mostrador
                gl.glColor3f(0.18f, 0.24f, 0.30f);
                dibujarCaja(gl, x-rw*0.80f, y+0.06f, z+rd*0.10f,
                            rw*1.60f, 0.50f, 0.04f);
                // Estantes en pared posterior
                // Estantes en pared posterior
             for (int s = 0; s < 3; s++) {
                float sy = y + 0.25f + s * 0.32f;
                gl.glColor3f(0.20f, 0.22f, 0.30f);
                dibujarCaja(gl, x-rw*0.75f, sy, z+rd*0.65f,
                rw*1.50f, 0.04f, rd*0.25f);
                // Frascos en estante
             for (int f = 0; f < 4; f++) {
        float fr = f == 0 ? 0.88f : f == 1 ? 0.22f : f == 2 ? 0.22f : 0.88f;
        float fg = f == 0 ? 0.22f : f == 1 ? 0.75f : f == 2 ? 0.44f : 0.70f;
        float fb = f == 0 ? 0.22f : f == 1 ? 0.38f : f == 2 ? 0.88f : 0.12f;
        gl.glColor3f(fr, fg, fb);
        dibujarCaja(gl, x-rw*0.65f + f*0.28f, sy+0.04f,
                    z+rd*0.68f, 0.14f, 0.22f, 0.12f);
    }
}
                // Computadora en mostrador
                gl.glColor3f(0.12f, 0.12f, 0.18f);
                dibujarCaja(gl, x+rw*0.35f, y+0.61f, z+rd*0.12f,
                            0.36f, 0.28f, 0.06f);
                gl.glColor3f(0.10f, 0.65f, 0.30f);
                dibujarCaja(gl, x+rw*0.37f, y+0.63f, z+rd*0.13f,
                            0.32f, 0.24f, 0.03f);
                break;

            case RADIOLOGIA:
                // Máquina de rayos X (forma cilíndrica simulada con cajas)
                gl.glColor3f(0.30f, 0.32f, 0.40f);
                dibujarCaja(gl, x-rw*0.30f, y+0.06f, z-rd*0.10f,
                            rw*0.60f, 0.70f, rd*0.60f);
                // Arco del escáner
                gl.glColor3f(0.22f, 0.24f, 0.32f);
                dibujarCaja(gl, x-rw*0.38f, y+0.55f, z-rd*0.18f,
                            0.10f, 0.55f, rd*0.76f);
                dibujarCaja(gl, x+rw*0.28f, y+0.55f, z-rd*0.18f,
                            0.10f, 0.55f, rd*0.76f);
                dibujarCaja(gl, x-rw*0.38f, y+1.05f, z-rd*0.18f,
                            rw*0.76f, 0.10f, rd*0.76f);
                // Camilla dentro del escáner
                gl.glColor3f(0.75f, 0.78f, 0.85f);
                dibujarCaja(gl, x-rw*0.25f, y+0.40f, z-rd*0.08f,
                            rw*0.50f, 0.08f, rd*0.55f);
                // Luz indicador
                gl.glDisable(GL2.GL_LIGHTING);
                gl.glColor3f(0.10f, 0.80f, 0.95f);
                dibujarCaja(gl, x-0.05f, y+0.75f, z-rd*0.20f,
                            0.10f, 0.08f, 0.06f);
                gl.glEnable(GL2.GL_LIGHTING);
                break;

            case ADMINISTRACION:
                // Escritorio en L
                gl.glColor3f(0.28f, 0.22f, 0.14f);
                dibujarCaja(gl, x-rw*0.70f, y+0.06f, z-rd*0.10f,
                            rw*1.40f, 0.45f, rd*0.26f);
                dibujarCaja(gl, x+rw*0.44f, y+0.06f, z-rd*0.10f,
                            rd*0.26f, 0.45f, rd*0.90f);
                // Monitor
                gl.glColor3f(0.10f, 0.10f, 0.16f);
                dibujarCaja(gl, x-rw*0.15f, y+0.51f, z-rd*0.08f,
                            0.40f, 0.32f, 0.06f);
                gl.glColor3f(0.15f, 0.40f, 0.75f);
                dibujarCaja(gl, x-rw*0.13f, y+0.53f, z-rd*0.07f,
                            0.36f, 0.28f, 0.03f);
                // Silla giratoria
                gl.glColor3f(0.14f, 0.14f, 0.20f);
                dibujarCaja(gl, x-rw*0.20f, y+0.30f, z+rd*0.25f,
                            0.48f, 0.06f, 0.48f);
                dibujarCaja(gl, x-rw*0.02f, y+0.06f, z+rd*0.45f,
                            0.06f, 0.24f, 0.06f);
                // Archivadores
                gl.glColor3f(0.18f, 0.22f, 0.32f);
                dibujarCaja(gl, x-rw*0.75f, y+0.06f, z+rd*0.45f,
                            0.38f, 0.80f, 0.32f);
                dibujarCaja(gl, x-rw*0.35f, y+0.06f, z+rd*0.45f,
                            0.38f, 0.80f, 0.32f);
                // Gavetas
                gl.glColor3f(0.25f, 0.30f, 0.42f);
                for (int g = 0; g < 3; g++)
                    dibujarCaja(gl, x-rw*0.74f, y+0.12f+g*0.26f,
                                z+rd*0.46f, 0.36f, 0.02f, 0.30f);
                break;

            case ASCENSOR:
                // Cabina del ascensor
                gl.glColor3f(0.22f, 0.22f, 0.30f);
                dibujarCaja(gl, x-rw*0.55f, y+0.06f, z-rd*0.55f,
                            rw*1.10f, rh*0.85f, rd*1.10f);
                // Puerta izquierda
                gl.glColor3f(0.30f, 0.32f, 0.44f);
                dibujarCaja(gl, x-rw*0.52f, y+0.06f, z-rd*0.58f,
                            rw*0.50f, rh*0.80f, 0.05f);
                // Puerta derecha
                dibujarCaja(gl, x+rw*0.02f, y+0.06f, z-rd*0.58f,
                            rw*0.50f, rh*0.80f, 0.05f);
                // Línea divisoria puertas
                gl.glColor3f(0.45f, 0.48f, 0.65f);
                dibujarCaja(gl, x-0.02f, y+0.06f, z-rd*0.59f,
                            0.04f, rh*0.80f, 0.06f);
                // Panel de botones
                gl.glColor3f(0.18f, 0.18f, 0.26f);
                dibujarCaja(gl, x+rw*0.42f, y+0.45f, z-rd*0.52f,
                            0.14f, 0.55f, 0.06f);
                // Botones
                for (int btn = 0; btn < 5; btn++) {
                    float bc = btn % 2 == 0 ? 0.65f : 0.22f;
                    gl.glColor3f(bc, bc*0.8f, 0.10f);
                    dibujarCaja(gl, x+rw*0.43f, y+0.50f+btn*0.09f,
                                z-rd*0.51f, 0.08f, 0.06f, 0.03f);
                }
                // Indicador de piso (pantallita)
                gl.glDisable(GL2.GL_LIGHTING);
                gl.glColor3f(0.10f, 0.85f, 0.35f);
                dibujarCaja(gl, x+rw*0.38f, y+rh*0.75f, z-rd*0.52f,
                            0.24f, 0.14f, 0.04f);
                gl.glEnable(GL2.GL_LIGHTING);
                // Rieles del techo
                gl.glColor3f(0.38f, 0.38f, 0.50f);
                dibujarCaja(gl, x-rw*0.50f, y+rh*0.83f, z-rd*0.56f,
                            rw*1.0f, 0.04f, 0.04f);
                break;

            default:
                // Sillas y mesa genérica para sala de espera/pasillo
                gl.glColor3f(0.20f, 0.22f, 0.30f);
                dibujarCaja(gl, x-rw*0.65f, y+0.30f, z-rd*0.10f,
                            rw*1.30f, 0.06f, rd*0.55f);
                // Patas mesa
                gl.glColor3f(0.16f, 0.18f, 0.24f);
                dibujarCaja(gl, x-rw*0.62f, y+0.06f, z-rd*0.08f,
                            0.06f, 0.24f, 0.06f);
                dibujarCaja(gl, x+rw*0.56f, y+0.06f, z-rd*0.08f,
                            0.06f, 0.24f, 0.06f);
                // Sillas alrededor
                for (int s = 0; s < 3; s++) {
                    float sx = x - rw*0.55f + s * rw*0.52f;
                    gl.glColor3f(0.24f, 0.18f, 0.12f);
                    dibujarCaja(gl, sx, y+0.30f, z+rd*0.30f,
                                0.38f, 0.06f, 0.38f);
                    gl.glColor3f(0.20f, 0.15f, 0.10f);
                    dibujarCaja(gl, sx+0.02f, y+0.36f, z+rd*0.62f,
                                0.34f, 0.38f, 0.05f);
                }
                break;
        }
    }
}

    // =========================================================================
    //  ARISTAS
    // =========================================================================
    private void dibujarAristas(GL2 gl) {
        gl.glDisable(GL2.GL_LIGHTING);
        List<Nodo> nodos = grafo.getNodos();
        for (int i = 0; i < nodos.size(); i++) {
            Nodo a = nodos.get(i);
            for (Grafo.Arista ar : grafo.getVecinos(i)) {
                if (ar.destino <= i) continue;
                if (enRuta(i, ar.destino)) continue;
                Nodo b = nodos.get(ar.destino);
                if (ar.esAscensor) {
                    gl.glColor4f(0.58f, 0.42f, 0.92f, 0.72f);
                    gl.glLineWidth(1.6f);
                    gl.glEnable(GL2.GL_LINE_STIPPLE);
                    gl.glLineStipple(2, (short)0xAAAA);
                } else if (ar.esPuente) {
                    gl.glColor4f(0.92f, 0.74f, 0.10f, 0.88f);
                    gl.glLineWidth(2.2f);
                    gl.glDisable(GL2.GL_LINE_STIPPLE);
                } else {
                    gl.glColor4f(0.24f, 0.27f, 0.44f, 0.82f);
                    gl.glLineWidth(1.1f);
                    gl.glDisable(GL2.GL_LINE_STIPPLE);
                }
                gl.glBegin(GL2.GL_LINES);
                gl.glVertex3f(a.x, a.y + 0.55f, a.z);
                gl.glVertex3f(b.x, b.y + 0.55f, b.z);
                gl.glEnd();
            }
        }
        gl.glDisable(GL2.GL_LINE_STIPPLE);
        gl.glLineWidth(1f);
        gl.glEnable(GL2.GL_LIGHTING);
    }

    // =========================================================================
    //  RUTA ÓPTIMA — con animación pulsante y flechas de dirección
    // =========================================================================
    private void dibujarRuta(GL2 gl) {
        List<Nodo> nodos = grafo.getNodos();
        float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;
        float pulso = 0.5f + 0.5f * (float)Math.sin(t * 2.5f);

        gl.glDisable(GL2.GL_LIGHTING);

        // Halo exterior (muy difuso)
        gl.glLineWidth(18f);
        gl.glColor4f(1.0f, 0.65f, 0.10f, 0.07f + 0.04f * pulso);
        gl.glBegin(GL2.GL_LINE_STRIP);
        for (int id : ruta) { Nodo n = nodos.get(id); gl.glVertex3f(n.x, n.y + 0.58f, n.z); }
        gl.glEnd();

        // Línea media naranja gruesa
        gl.glLineWidth(6f);
        gl.glColor4f(1.0f, 0.76f, 0.08f, 0.65f + 0.12f * pulso);
        gl.glBegin(GL2.GL_LINE_STRIP);
        for (int id : ruta) { Nodo n = nodos.get(id); gl.glVertex3f(n.x, n.y + 0.58f, n.z); }
        gl.glEnd();

        // Línea central brillante
        gl.glLineWidth(2.5f);
        gl.glColor3f(1.0f, 0.96f, 0.65f);
        gl.glBegin(GL2.GL_LINE_STRIP);
        for (int id : ruta) { Nodo n = nodos.get(id); gl.glVertex3f(n.x, n.y + 0.58f, n.z); }
        gl.glEnd();

        gl.glLineWidth(1f);
        gl.glEnable(GL2.GL_LIGHTING);

        // Esferas en nodos de ruta
        for (int k = 0; k < ruta.size(); k++) {
            Nodo nd = nodos.get(ruta.get(k));
            gl.glPushMatrix();
            gl.glTranslatef(nd.x, nd.y + 0.58f, nd.z);
            if (k == 0)                       gl.glColor3f(0.10f, 0.96f, 0.50f);
            else if (k == ruta.size() - 1)    gl.glColor3f(0.96f, 0.14f, 0.14f);
            else {
                float sp = 0.5f + 0.5f*(float)Math.sin(t*3.0f + k*0.7f);
                gl.glColor3f(1.0f, 0.78f + 0.12f*sp, 0.08f);
            }
            glut.glutSolidSphere(0.22, 16, 16);
            gl.glPopMatrix();
        }

        // Flechas de dirección entre nodos consecutivos
        for (int k = 0; k < ruta.size() - 1; k++) {
            Nodo a = nodos.get(ruta.get(k));
            Nodo b = nodos.get(ruta.get(k + 1));
            float mx = (a.x + b.x) / 2f;
            float my = (a.y + b.y) / 2f + 0.60f;
            float mz = (a.z + b.z) / 2f;
            float dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z;
            float len = (float)Math.sqrt(dx*dx + dy*dy + dz*dz);
            if (len < 0.01f) continue;
            dx /= len; dy /= len; dz /= len;

            // Triángulo (flecha) en el punto medio
            float perp = 0.22f;
            float nx2 = -dz * perp, nz2 = dx * perp; // normal en XZ
            gl.glDisable(GL2.GL_LIGHTING);
            gl.glColor4f(1.0f, 0.92f, 0.30f, 0.88f);
            gl.glBegin(GL2.GL_TRIANGLES);
            // Punta
            gl.glVertex3f(mx + dx*0.32f, my, mz + dz*0.32f);
            // Base izq
            gl.glVertex3f(mx - dx*0.16f + nx2, my, mz - dz*0.16f + nz2);
            // Base der
            gl.glVertex3f(mx - dx*0.16f - nx2, my, mz - dz*0.16f - nz2);
            gl.glEnd();
            gl.glEnable(GL2.GL_LIGHTING);
        }

        // Etiquetas de peso de cada tramo
        gl.glDisable(GL2.GL_LIGHTING);
        for (int k = 0; k < ruta.size() - 1; k++) {
            Nodo a = nodos.get(ruta.get(k));
            Nodo b = nodos.get(ruta.get(k + 1));
            float mx = (a.x + b.x) / 2f;
            float my = (a.y + b.y) / 2f + 0.95f;
            float mz = (a.z + b.z) / 2f;
            double peso = 0;
            for (Grafo.Arista ar : grafo.getVecinos(ruta.get(k)))
                if (ar.destino == ruta.get(k + 1)) { peso = ar.peso; break; }
            gl.glColor3f(1.0f, 0.92f, 0.38f);
            gl.glRasterPos3f(mx, my, mz);
            glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10,
                String.format("%.0fm", peso));
        }
        gl.glEnable(GL2.GL_LIGHTING);
    }

    // =========================================================================
    //  HELPERS
    // =========================================================================
    private boolean enRuta(int a, int b) {
        if (ruta == null || ruta.size() < 2) return false;
        for (int i = 0; i < ruta.size() - 1; i++)
            if ((ruta.get(i)==a && ruta.get(i+1)==b) ||
                (ruta.get(i)==b && ruta.get(i+1)==a)) return true;
        return false;
    }
    private void dibujarTooltips(GL2 gl) {
    if (ruta == null || ruta.isEmpty()) return;
    if (nodosVisitados == null || nodosVisitados.isEmpty()) return;

    float t = (System.currentTimeMillis() - tiempoInicio) / 1000.0f;
    List<Nodo> nodos = grafo.getNodos();

    gl.glDisable(GL2.GL_LIGHTING);
    gl.glDisable(GL2.GL_DEPTH_TEST); // siempre visible aunque esté dentro del edificio

    for (int id : nodosVisitados) {
        if (id < 0 || id >= nodos.size()) continue;
        Nodo nd = nodos.get(id);

        float[] col = COLORES[Math.min(nd.tipo.ordinal(), COLORES.length - 1)];

        // Animación de flotación suave (fase distinta por nodo)
        float fase  = id * 0.85f;
        float floatY = (float)Math.sin(t * 1.4f + fase) * 0.25f;

        // Posición base del globo — bastante por encima de la habitación
        float tx = nd.x;
        float ty = nd.y + 3.80f + floatY;
        float tz = nd.z - 0.10f; // ligeramente al frente

        String nombreStr = nd.nombre.toUpperCase();
        String pisoStr   = "P" + nd.piso + " · " + nd.tipo.name().replace("_", " ");
        float charW  = 0.068f;
        float bw     = Math.max(1.60f, Math.max(
        nombreStr.length() * charW,
        pisoStr.length()   * charW * 0.80f) + 0.55f);
        float bh     = 0.72f;

        // ── Cola del globo (triángulo apuntando a la habitación) ──────────
        gl.glDepthMask(false);
        gl.glColor4f(col[0]*0.15f, col[1]*0.15f, col[2]*0.25f, 0.88f);
        gl.glBegin(GL2.GL_TRIANGLES);
        gl.glVertex3f(tx - 0.15f, ty - 0.02f,       tz);
        gl.glVertex3f(tx + 0.15f, ty - 0.02f,       tz);
        gl.glVertex3f(tx,         nd.y + 2.20f,     tz);
        gl.glEnd();
        // Borde de la cola
        gl.glColor4f(col[0], col[1], col[2], 0.70f);
        gl.glLineWidth(1.2f);
        gl.glBegin(GL2.GL_LINE_STRIP);
        gl.glVertex3f(tx - 0.15f, ty - 0.02f,   tz);
        gl.glVertex3f(tx,         nd.y + 2.20f, tz);
        gl.glVertex3f(tx + 0.15f, ty - 0.02f,   tz);
        gl.glEnd();
        gl.glLineWidth(1f);

        // ── Fondo del globo ───────────────────────────────────────────────
        // Sombra
        gl.glColor4f(0.00f, 0.00f, 0.00f, 0.35f);
        dibujarCaja(gl, tx - bw/2 + 0.06f, ty - 0.06f, tz - 0.02f,
                    bw, bh, 0.06f);
        // Cuerpo principal oscuro
        gl.glColor4f(0.03f, 0.04f, 0.12f, 0.92f);
        dibujarCaja(gl, tx - bw/2, ty, tz,
                    bw, bh, 0.07f);
        // Gradiente superior (banda más clara)
        gl.glColor4f(0.06f, 0.08f, 0.22f, 0.88f);
        dibujarCaja(gl, tx - bw/2, ty + bh*0.65f, tz + 0.001f,
                    bw, bh*0.35f, 0.06f);
        gl.glDepthMask(true);

        // ── Borde neón del globo ──────────────────────────────────────────
        gl.glColor4f(col[0], col[1], col[2], 0.95f);
        gl.glLineWidth(2.0f);
        gl.glBegin(GL2.GL_LINE_LOOP);
        float r = 0.12f; // radio esquinas redondeadas simulado
        // Esquina sup-izq
        gl.glVertex3f(tx - bw/2 + r, ty + bh, tz + 0.08f);
        // Esquina sup-der
        gl.glVertex3f(tx + bw/2 - r, ty + bh, tz + 0.08f);
        // Esquina inf-der
        gl.glVertex3f(tx + bw/2,     ty + r,  tz + 0.08f);
        gl.glVertex3f(tx + bw/2,     ty,      tz + 0.08f);
        // Cola der
        gl.glVertex3f(tx + 0.15f,    ty,      tz + 0.08f);
        // Cola izq
        gl.glVertex3f(tx - 0.15f,    ty,      tz + 0.08f);
        // Esquina inf-izq
        gl.glVertex3f(tx - bw/2,     ty,      tz + 0.08f);
        gl.glVertex3f(tx - bw/2,     ty + r,  tz + 0.08f);
        gl.glEnd();
        gl.glLineWidth(1f);

        // Borde inferior acento (barra de color zona)
        gl.glColor4f(col[0], col[1], col[2], 1.00f);
        gl.glLineWidth(3.0f);
        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(tx - bw/2 + 0.05f, ty + 0.01f, tz + 0.09f);
        gl.glVertex3f(tx + bw/2 - 0.05f, ty + 0.01f, tz + 0.09f);
        gl.glEnd();
        gl.glLineWidth(1f);

        // ── Punto de color (indicador de zona) ───────────────────────────
        gl.glColor3f(col[0], col[1], col[2]);
        gl.glPushMatrix();
        gl.glTranslatef(tx - bw/2 + 0.22f, ty + bh*0.55f, tz + 0.09f);
        glut.glutSolidSphere(0.07, 10, 10);
        gl.glPopMatrix();
        // Halo del punto
        gl.glDepthMask(false);
        gl.glColor4f(col[0], col[1], col[2], 0.20f);
        gl.glPushMatrix();
        gl.glTranslatef(tx - bw/2 + 0.22f, ty + bh*0.55f, tz + 0.09f);
        glut.glutSolidSphere(0.14, 10, 10);
        gl.glPopMatrix();
        gl.glDepthMask(true);

        // ── Texto principal — nombre grande en Courier ────────────────────
        // Texto principal centrado
// Texto secundario centrado
// Texto principal centrado
gl.glColor3f(
    Math.min(col[0] * 1.5f + 0.4f, 1.0f),
    Math.min(col[1] * 1.5f + 0.4f, 1.0f),
    Math.min(col[2] * 1.5f + 0.4f, 1.0f));
float anchoNombre = nombreStr.length() * 0.058f;
float anchoPiso   = pisoStr.length()   * 0.048f;
gl.glRasterPos3f(tx - anchoNombre/2, ty + bh*0.42f, tz + 0.10f);
glut.glutBitmapString(GLUT.BITMAP_9_BY_15, nombreStr);

// Texto secundario centrado
gl.glColor3f(col[0]*0.7f+0.2f, col[1]*0.7f+0.2f, col[2]*0.7f+0.2f);
gl.glRasterPos3f(tx - anchoPiso/2, ty + bh*0.15f, tz + 0.10f);
glut.glutBitmapString(GLUT.BITMAP_8_BY_13, pisoStr);
nd.tipo.name().replace("_", " ");
        // ── Línea de conexión globo → habitación ──────────────────────────
        gl.glDepthMask(false);
        gl.glColor4f(col[0], col[1], col[2], 0.25f);
        gl.glLineWidth(1.0f);
        gl.glEnable(GL2.GL_LINE_STIPPLE);
        gl.glLineStipple(2, (short) 0xAAAA);
        gl.glBegin(GL2.GL_LINES);
        gl.glVertex3f(tx, ty,          tz + 0.09f);
        gl.glVertex3f(tx, nd.y + 2.20f, tz);
        gl.glEnd();
        gl.glDisable(GL2.GL_LINE_STIPPLE);
        gl.glLineWidth(1f);
        gl.glDepthMask(true);
    }

    gl.glEnable(GL2.GL_DEPTH_TEST);
    gl.glEnable(GL2.GL_LIGHTING);
}

    private void dibujarCaja(GL2 gl, float x, float y, float z,
                              float w, float h, float d) {
        gl.glPushMatrix();
        gl.glTranslatef(x + w/2, y + h/2, z + d/2);
        gl.glScalef(w, h, d);
        glut.glutSolidCube(1f);
        gl.glPopMatrix();
    }
}