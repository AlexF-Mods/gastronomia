package io.github.alexf6.gastronomia.plant;

/** Etapas de las matas altas y del mango. Sin tipos de Minecraft. Todo es O(1). */
public final class PlantGrowth {

    /** Etapa con fruto de una mata alta. */
    public static final int RIPE = 3;
    /** Etapa a la que vuelve una mata al cosecharla sin arrancarla. */
    public static final int PICKED = 2;
    /** Desde esta etapa la mata ocupa dos bloques. */
    private static final int FIRST_TALL = 2;

    private static final int ODDS_ON_WET_FARMLAND = 7;
    private static final int ODDS_ELSEWHERE = 14;

    private PlantGrowth() {
    }

    public static boolean isTall(int age) {
        return age >= FIRST_TALL;
    }

    /** Si la mata puede pasar a la etapa siguiente. */
    public static boolean canGrow(int age, boolean roomAbove) {
        return age < RIPE && (roomAbove || !isTall(age + 1));
    }

    /** Un tick aleatorio de cada cuántos hace crecer la mata. A 3 ticks aleatorios por sección, cada uno tarda unos 68 s. */
    public static int odds(boolean wetFarmland) {
        return wetFarmland ? ODDS_ON_WET_FARMLAND : ODDS_ELSEWHERE;
    }
}
