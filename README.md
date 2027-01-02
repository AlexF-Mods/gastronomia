# Gastronomía

Fabric, Minecraft 26.3, Java 25. Mod de gastronomía y consumibles con buffs pensados para supervivencia y PvP, además de ocho cultivos colombianos que se generan en el mundo y se pueden sembrar. Hay que tener el mod en cliente y servidor.

## Cultivos e ingredientes

- **Cafeto silvestre (`wild_coffee`)**: aparece en biomas de jungla, bosque y colinas. Al romperlo suelta **cerezas de café**, que también pueden aparecer ocasionalmente en hierba alta y cofres de aldeas.
  - Se siembra directamente en tierra arada (`coffee_crop`) y, al tostarse en horno, ahumador o fogata, produce **granos de café tostados**.
- **Ají silvestre (`wild_chili`)**: aparece en sabana, jungla y llanuras. Suelta **ají picante** y **semillas de ají** (también en hierba y cofres de aldeas).
  - Las semillas se siembran en tierra arada (`chili_crop`), y un ají picante se puede desgranar en 2 semillas en la mesa de crafteo.

### Matas y frutas

Todas aparecen silvestres. En tierra arada húmeda crecen el doble de rápido, y el polvo de hueso las adelanta una etapa.

| Planta | Dónde aparece | Se siembra con | Cosecha |
|---|---|---|---|
| **Yuca** | Sabana, jungla y llanuras | Yuca, en tierra arada | Se arranca |
| **Maíz** | Sabana y llanuras; a veces en la hierba alta | Maíz | Se arranca |
| **Lulo** | Bosque y colinas | Semillas de lulo | Clic derecho; la mata vuelve a dar |
| **Maracuyá** | Jungla y bosque | Semillas de maracuyá | Clic derecho; la mata vuelve a dar |
| **Plátano** | Jungla y pantano | Hijuelo de plátano | Clic derecho: plátanos y hoja; la mata vuelve a dar |
| **Mango** | Árbol en jungla, sabana y llanuras | Brote de mango | Clic derecho en las hojas: verde da mango biche, naranja da mango maduro |

- El maíz, el lulo, el maracuyá y el plátano también se siembran en césped o tierra, y necesitan **dos bloques de alto libres**.
- Un lulo o un maracuyá da 2 semillas en la mesa de crafteo, y un mango maduro da 1 brote.
- Los cofres de aldea pueden traer maíz, yuca e hijuelos.

## Consumibles y efectos

| Ítem | Receta | Efectos al consumir |
|---|---|---|
| **Tinto (Café de origen)** | Granos tostados + botella de vidrio + cubeta de agua | Velocidad I y Prisa Minera I (3 min). Limpia Ceguera, Fatiga Minera y Oscuridad. Devuelve la botella. Se puede tomar con hambre llena. |
| **Bandeja Paisa** | Chuleta cocida + filete cocido + huevo + papa + trigo + tazón | Llena toda el hambre (20) y saturación. Otorga Absorción II (2 min) y aplica Lentitud I por 30 s (*el mal del puerco*). Tarda el doble en comerse (3.2 s) y devuelve el tazón. |
| **Empanada** | 2 trigo + filete cocido + papa (da 2) | Regeneración II rápida (5 s). |
| **Empanada con ají** | Empanada + ají picante | Regeneración II (5 s), Fuerza I (25 s) y Resistencia al Fuego (30 s). |
| **Aguardiente** | 2 caña de azúcar + papa + botella de vidrio + cubeta de agua | Fuerza II y Resistencia I (45 s), aplica Náuseas y tambaleo visual de cámara (15 s). Devuelve la botella. |
| **Chirrinchi** | Caña de azúcar + bayas dulces + ají picante + botella de vidrio + cubeta de agua | Fuerza II y Resistencia II (30 s), aplica Náuseas y fuerte tambaleo visual de cámara (25 s). Devuelve la botella. |
| **Bon Bon Bum** | Azúcar + palo + bayas dulces (da 2) o manzana (da 3) | Consumo rápido (0.8 s, como algas secas), comible con hambre llena, cura 2 corazones al instante (cooldown 1.5 s). |
| **Chocoramo** | Cacao + trigo + huevo + azúcar (da 2) | Consumo rápido (0.8 s), comible con hambre llena, cura 3 corazones al instante (cooldown 2 s). |

## Comida de casa

| Ítem | Receta | Efectos al consumir |
|---|---|---|
| **Masa de maíz** | 2 maíz (da 2) | Ingrediente |
| **Mazorca asada** | Maíz al horno, ahumador o fogata | Velocidad (20 s) |
| **Arepa** | Masa de maíz al horno, ahumador o fogata | Prisa Minera (30 s) |
| **Patacón** | Plátano al horno, ahumador o fogata | Resistencia (20 s) |
| **Pandebono** | Yuca + queso + huevo (da 3) | Regeneración breve (4 s) |
| **Lulada** | 2 lulos + azúcar + 2 botellas de vidrio + cubeta de agua (da 2) | Recupera el aire; Prisa Minera (60 s) y Respiración Acuática (30 s) |
| **Jugo de maracuyá** | 2 maracuyás + lo mismo (da 2) | Quita Náuseas; Regeneración (12 s) |
| **Jugo de mango** | 2 mangos, maduros o biches, + lo mismo (da 2) | Apaga el fuego; Velocidad (60 s) y Resistencia al Fuego (15 s) |

## Olla de barro

`olla_barro` cocina sobre fogata, fuego, lava, magma u horno encendido. Tiene 4 casillas de ingredientes, sin orden, y una de salida. Agua es un balde o un frasco de agua.

| Plato | Ingredientes | Efectos |
|---|---|---|
| **Aguapanela caliente** | agua + azúcar o caña | Quita el frío; Velocidad y Prisa Minera |
| **Caldo de costilla** | agua + res + papa | Cura 2 corazones, quita Náuseas y Fatiga Minera; Velocidad |
| **Ajiaco santafereño** | agua + pollo + papa + leche, zanahoria, bayas o maíz | Absorción II |
| **Sancocho trifásico** | agua + res, cerdo o pollo + papa o yuca + zanahoria, remolacha, plátano o maíz | Regeneración y Fuerza |
| **Tinto** (2) | agua + café tostado + azúcar o caña | los del tinto |
| **Empanada con ají** (2) | ají + trigo + res o cerdo + papa | los de la empanada con ají |
| **Café campesino** (2) | agua + cacao + azúcar | Velocidad |
| **Queso costeño** (2) | leche | Quita el Veneno |
| **Tamal** (2) | masa de maíz + cerdo o pollo + zanahoria o papa + hoja de plátano | Cura 2 corazones; Absorción (90 s) y Resistencia (45 s) |
| **Buñuelo** (4) | masa de maíz + queso + huevo | Supersalto (20 s) |
| **Arepa de huevo** | arepa + huevo | Prisa Minera (60 s) y Fuerza (30 s) |

Si los ingredientes sirven para ajiaco y para sancocho (pollo, papa y zanahoria o maíz), sale ajiaco.

El vendedor ambulante de `comerciocriollo` también vende **mango biche**, **lulo** y **maracuyá**.

La olla estaba en `puebloyparamo` 1.x y las frutas en `mitosyfauna` 1.x. Los mundos guardados con esos ids cargan solos (`LegacyIds`). No se puede combinar con versiones de esos mods anteriores a 2.0.0.

## Logros

Nueve logros en una pestaña propia guían desde la primera planta silvestre hasta **Colombia en un plato**, que pide comer nueve platos típicos.

## Configuración

`config/gastronomia.json` se crea en el primer arranque. Permite ajustar las duraciones de los efectos, la intensidad del tambaleo de cámara (`cameraWobbleIntensity`) y la curación instantánea de Bon Bon Bum y Chocoramo, y el tiempo de cocción de la olla (`ollaCookTimeTicks`, 20–1200 ticks, 160 por defecto) (los tooltips reflejan automáticamente los valores configurados). Los valores fuera de rango se corrigen automáticamente y, si el archivo es inválido, se usan los valores por defecto sin sobrescribirlo.

## Desarrollo

```bash
./gradlew test        # pruebas de configuración, perfiles y tambaleo de cámara
python3 -B tools/build_dishes.py   # modelos 3D de los platos y de la olla
```

Cada plato es una función de `tools/build_dishes.py` que esculpe cubos de 1 px; `tools/voxel.py` los convierte en un modelo con pocas caras y su textura. Se edita el script, no el JSON ni el PNG. El icono plano se sigue usando en las partículas al comer.

| Clase | Responsabilidad |
|---|---|
| `GastronomiaMod` | Inicialización principal del mod (`MOD_ID = "gastronomia"`) |
| `GastronomiaConfig` | Lectura, validación y límites de `config/gastronomia.json` |
| `GastronomiaCropBlock`, `WildCropBlock`, `ModBlocks` | Cultivos agrícolas y plantas silvestres |
| `plant/PlantGrowth` | Etapas y velocidad de crecimiento, sin tipos de Minecraft |
| `plant/TallPlantBlock`, `plant/Harvest` | Matas de dos bloques y su cosecha (`loot_table/harvest/`) |
| `plant/MangoLeavesBlock`, `plant/MangoSaplingBlock` | Árbol de mango |
| `ConsumableProfile`, `ConsumableTooltipFormatter`, `GastronomiaConsumableItem`, `ModItems` | Perfil de consumibles, tooltips dinámicos, registro de ítems y pestaña creativa |
| `ModOlla`, `olla/`, `client/ClayPotScreen` | Olla de barro: bloque, menú, pantalla, recetas y su lógica pura (`OllaLogic`) |
| `DescribedItem` | Platos y frutas con un efecto fijo |
| `LegacyIds` | Alias de los ids que venían de `puebloyparamo` y `mitosyfauna` |
| `ModWorldgen`, `ModLootModifiers` | Generación natural de cultivos silvestres, drops en hierba y cofres de aldea |
| `client/GastronomiaClient`, `client/DrunkCameraHandler`, `mixin/CameraSwayMixin` | Desplazamiento visual suave por frame en la cámara durante Náuseas por Aguardiente y Chirrinchi |
