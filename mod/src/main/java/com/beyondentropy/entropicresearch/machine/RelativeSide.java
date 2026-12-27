package com.beyondentropy.entropicresearch.machine;

import net.minecraft.core.Direction;

/**
 * Faces relatives d'une machine mono-bloc par rapport à son orientation frontale ({@code FACING}),
 * suivant la convention de Mekanism (Gauche / Droite vus face à l'avant de la machine).
 */
public enum RelativeSide {
    TOP("top", "short.top"),
    BOTTOM("bottom", "short.bottom"),
    FRONT("front", "short.front"),
    BACK("back", "short.back"),
    LEFT("left", "short.left"),
    RIGHT("right", "short.right");

    public static final RelativeSide[] VALUES = values();

    private final String id;
    private final String shortKeySuffix;

    RelativeSide(String id, String shortKeySuffix) {
        this.id = id;
        this.shortKeySuffix = shortKeySuffix;
    }

    public String id() {
        return id;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String translationKey() {
        return "side.entropic_research." + id;
    }

    public String shortLabelKey() {
        return "side.entropic_research." + shortKeySuffix;
    }

    /**
     * Convertit cette face relative en direction monde selon l'orientation frontale de la machine.
     * Quand le joueur regarde la face avant ({@code facing}), sa gauche correspond à {@code facing.getClockWise()}
     * et sa droite à {@code facing.getCounterClockWise()}.
     */
    public Direction toWorldDirection(Direction facing) {
        Direction horizontal = (facing != null && facing.getAxis().isHorizontal()) ? facing : Direction.NORTH;
        return switch (this) {
            case TOP -> Direction.UP;
            case BOTTOM -> Direction.DOWN;
            case FRONT -> horizontal;
            case BACK -> horizontal.getOpposite();
            case LEFT -> horizontal.getClockWise();
            case RIGHT -> horizontal.getCounterClockWise();
        };
    }

    public static RelativeSide fromWorldDirection(Direction facing, Direction worldDir) {
        Direction horizontal = (facing != null && facing.getAxis().isHorizontal()) ? facing : Direction.NORTH;
        if (worldDir == Direction.UP) return TOP;
        if (worldDir == Direction.DOWN) return BOTTOM;
        if (worldDir == horizontal) return FRONT;
        if (worldDir == horizontal.getOpposite()) return BACK;
        if (worldDir == horizontal.getClockWise()) return LEFT;
        return RIGHT;
    }

    public static String worldDirectionKey(Direction direction) {
        return "direction.entropic_research." + direction.getName();
    }
}
