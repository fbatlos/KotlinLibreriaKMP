# Rediseño visual de LeafRead

**Objetivo:** que LeafRead parezca un producto cuidado al enseñarlo a empresas, sin cambiar lo que ya funciona.

## Enfoque elegido
Crear un sistema visual y pasar cada pantalla a él, por fases. Descartado retocar pantalla a pantalla (seguiría desigual) y rehacer la app (arriesga lo que funciona).

## Estilo
- Las portadas mandan. Fondo crema, texto casi negro, verde bosque solo para acciones y un tono cálido para detalles.
- Letra con carácter editorial en títulos y otra muy legible en el resto, ambas con licencia libre.
- Modo claro y oscuro. Contraste mínimo de texto: 4,5:1.
- Precios como «18,90 €». Sin opiniones no se enseña «0.0». El stock se explica con palabras.

## Fases (un PR por fase)
1. **Base:** tema, letras, espacios, botón principal, formato de precios y valoraciones. Material 3 convive con Material 2 hasta migrar todas las pantallas.
2. **Escaparate:** inicio, catálogo y ficha; columnas según el ancho; menú lateral fijo en escritorio.
3. **Compra y cuenta:** cesta, pago, pedidos, perfil, registro e inicio de sesión. Al terminar se activa el modo oscuro.
4. **Acabado:** siluetas de carga, pantallas vacías útiles, aviso de servidor despertando y animaciones discretas.
5. **Presentación:** capturas en el README y en la web, y vídeo corto.

## Fuera de alcance
La zona de administrador solo hereda colores y letras. No cambian la API ni los ViewModel, salvo necesidad de una pantalla.

## Cada fase termina con
Tests en verde, escritorio y Android compilando, y capturas de antes y después.
