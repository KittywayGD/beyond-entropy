package com.beyondentropy.entropicresearch.machine;

public enum MachineState {
    IDLE("status.entropic_research.idle", 0x9AA0A6),
    WORKING("status.entropic_research.working", 0x4CAF50),
    BLOCKED_OUTPUT("status.entropic_research.blocked_output", 0xFF9800),
    NO_ENERGY("status.entropic_research.no_energy", 0xF44336),
    BOOTING("status.entropic_research.booting", 0x38BDF8),
    PAUSED("status.entropic_research.paused", 0xEF5350);

    private final String translationKey;
    private final int colorRgb;

    MachineState(String translationKey, int colorRgb) {
        this.translationKey = translationKey;
        this.colorRgb = colorRgb;
    }

    public String translationKey() {
        return translationKey;
    }

    public int colorRgb() {
        return colorRgb;
    }

    public static MachineState byOrdinal(int ordinal) {
        MachineState[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : IDLE;
    }
}
