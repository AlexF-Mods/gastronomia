# Gastronomía

Fabric, Minecraft 26.3, Java 25. Mod de gastronomía y consumibles con buffs pensados para supervivencia y PvP, además de cultivos completos de café y ají picante que se generan en el mundo. Hay que tener el mod en cliente y servidor.

## Cultivos e ingredientes

- **Cafeto silvestre (`wild_coffee`)**: aparece en biomas de jungla, bosque y colinas. Al romperlo suelta **cerezas de café**, que también pueden aparecer ocasionalmente en hierba alta y cofres de aldeas.
  - Se siembra directamente en tierra arada (`coffee_crop`) y, al tostarse en horno, ahumador o fogata, produce **granos de café tostados**.
- **Ají silvestre (`wild_chili`)**: aparece en sabana, jungla y llanuras. Suelta **ají picante** y **semillas de ají** (también en hierba y cofres de aldeas).
  - Las semillas se siembran en tierra arada (`chili_crop`), y un ají picante se puede desgranar en 2 semillas en la mesa de crafteo.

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

## Olla de barro

`olla_barro` cocina sobre fogata, fuego, lava, magma u horno encendido. Tiene 4 casillas de ingredientes, sin orden, y una de salida. Agua es un balde o un frasco de agua.

| Plato | Ingredientes | Efectos |
|---|---|---|
| **Aguapanela caliente** | agua + azúcar o caña | Quita el frío; Velocidad y Prisa Minera |
| **Caldo de costilla** | agua + res + papa | Cura 2 corazones, quita Náuseas y Fatiga Minera; Velocidad |
| **Ajiaco santafereño** | agua + pollo + papa + leche, zanahoria o bayas | Absorción II |
| **Sancocho trifásico** | agua + res, cerdo o pollo + papa + zanahoria o remolacha | Regeneración y Fuerza |
| **Tinto** (2) | agua + café tostado + azúcar o caña | los del tinto |
| **Empanada con ají** (2) | ají + trigo + res o cerdo + papa | los de la empanada con ají |
| **Café campesino** (2) | agua + cacao + azúcar | Velocidad |

**Mango biche**, **lulo** y **maracuyá** no tienen receta: los vende el vendedor ambulante de `comerciocriollo`.

La olla estaba en `puebloyparamo` 1.x y las frutas en `mitosyfauna` 1.x. Los mundos guardados con esos ids cargan solos (`LegacyIds`). No se puede combinar con versiones de esos mods anteriores a 2.0.0.

## Configuración

`config/gastronomia.json` se crea en el primer arranque. Permite ajustar las duraciones de los efectos, la intensidad del tambaleo de cámara (`cameraWobbleIntensity`) y la curación instantánea de Bon Bon Bum y Chocoramo, y el tiempo de cocción de la olla (`ollaCookTimeTicks`, 20–1200 ticks, 160 por defecto) (los tooltips reflejan automáticamente los valores configurados). Los valores fuera de rango se corrigen automáticamente y, si el archivo es inválido, se usan los valores por defecto sin sobrescribirlo.

## Desarrollo

```bash
./gradlew test        # pruebas de configuración, perfiles y tambaleo de cámara
./gradlew build       # compila, prueba y deja el jar en build/libs/
```

| Clase | Responsabilidad |
|---|---|
| `GastronomiaMod` | Inicialización principal del mod (`MOD_ID = "gastronomia"`) |
| `GastronomiaConfig` | Lectura, validación y límites de `config/gastronomia.json` |
| `GastronomiaCropBlock`, `WildCropBlock`, `ModBlocks` | Cultivos agrícolas y plantas silvestres |
| `ConsumableProfile`, `ConsumableTooltipFormatter`, `GastronomiaConsumableItem`, `ModItems` | Perfil de consumibles, tooltips dinámicos, registro de ítems y pestaña creativa |
| `ModOlla`, `olla/`, `client/ClayPotScreen` | Olla de barro: bloque, menú, pantalla, recetas y su lógica pura (`OllaLogic`) |
| `DescribedItem` | Platos y frutas con un efecto fijo |
| `LegacyIds` | Alias de los ids que venían de `puebloyparamo` y `mitosyfauna` |
| `ModWorldgen`, `ModLootModifiers` | Generación natural de cultivos silvestres, drops en hierba y cofres de aldea |
| `client/GastronomiaClient`, `client/DrunkCameraHandler`, `mixin/CameraSwayMixin` | Desplazamiento visual suave por frame en la cámara durante Náuseas por Aguardiente y Chirrinchi |
