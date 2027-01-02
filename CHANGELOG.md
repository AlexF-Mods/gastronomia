# Changelog

## 1.1.0 (sin publicar)

- Seis cultivos nuevos: yuca, maíz, lulo, maracuyá, plátano y árbol de mango. Todos aparecen silvestres. El lulo, el maracuyá, el plátano y el mango vuelven a dar fruto sin arrancarlos.
- Comida nueva: mazorca asada, arepa, arepa de huevo, patacón, tamal, buñuelo, pandebono, queso costeño, lulada, jugo de maracuyá y jugo de mango.
- El sancocho acepta yuca, plátano y maíz; el ajiaco acepta maíz.
- Platos, bebidas, frutas y cosechas en 3D, en la mano, en el suelo, en un marco y en el inventario. La olla de barro es redonda y su fuego se ve.
- Nueve logros en una pestaña propia.
- Español de España: «patata» y «zumo» en lugar de «papa» y «jugo».
- Corregido: los aldeanos y animales ya no intentan atravesar la olla de barro: la rodean.
- Corregido: el café y el ají silvestres casi no aparecían en 26.3, porque la etiqueta `dirt` ya no incluye el césped.
- Corregido: la lluvia y la nieve atravesaban la olla de barro en 26.3.
- Olla de barro con aguapanela, caldo de costilla, ajiaco y sancocho, que venían de `puebloyparamo`. El tinto, la empanada con ají y el café campesino también se cocinan en ella.
- Mango biche, lulo, maracuyá y café campesino, que venían de `mitosyfauna`.
- Los mundos con los ids antiguos conservan todo; `ollaCookTimeTicks` se lee de `config/puebloyparamo.json` mientras no esté aquí.
- Corregido: el mod no compilaba en 26.3 y sus recetas impedían cargar el mundo.
- Corregido: tablas de botín y generación de plantas silvestres en el formato de 26.3.
- Corregido: el café y el ají silvestres podían reemplazar bloques sólidos al generarse (por ejemplo, el piso de un pueblo). Ahora solo crecen en aire sobre tierra o césped.

## 1.0.0

- Lanzamiento inicial del mod **Gastronomía** para Minecraft 26.3 (Fabric).
- Cultivos completos de café (`coffee_crop`, `wild_coffee`) y ají picante (`chili_crop`, `wild_chili`) con generación natural, drops en hierba y cofres de aldeas.
- Consumibles: Tinto (Café de origen), Bandeja Paisa, Empanada, Empanada con ají, Aguardiente, Chirrinchi, Bon Bon Bum y Chocoramo.
- Tambaleo visual de cámara por frame (`CameraSwayMixin`) configurable en el cliente al tomar Aguardiente o Chirrinchi.
- Archivo de configuración `config/gastronomia.json`, pestaña creativa propia + Comida y Bebidas, tooltips dinámicos y traducciones (`es_co`, `es_es`, `es_ar`, `es_mx`, `en_us`).
