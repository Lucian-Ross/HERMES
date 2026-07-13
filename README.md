# HERMES - Hospital 3D con Dijkstra

## Estructura
src/hermes/
  Main.java           - Punto de entrada
  Grafo.java          - Grafo ponderado + Dijkstra
  Nodo.java           - Nodo del grafo (zona del hospital)
  Hospital3D.java     - Renderizado OpenGL 3D con JOGL
  PanelGrafo2D.java   - Panel lateral con grafo 2D
  VentanaPrincipal.java - Ventana principal con ambos paneles
  CamaraControl.java  - Control de rotación con mouse

## Dependencias JOGL
Descargar de: https://jogamp.org/deployment/jogamp-current/archive/jogamp-all-platforms.7z
Extraer y agregar al classpath: jogl-all.jar, gluegen-rt.jar + natives

## Compilar (VS Code terminal)
javac -cp "lib/*" -d bin src/hermes/*.java

## Ejecutar
java -cp "bin:lib/*" hermes.Main
