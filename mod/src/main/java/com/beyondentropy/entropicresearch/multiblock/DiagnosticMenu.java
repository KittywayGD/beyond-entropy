package com.beyondentropy.entropicresearch.multiblock;

import org.jetbrains.annotations.Nullable;

/** Menu d'un multiblock dont l'écran peut afficher la cause du blocage. */
public interface DiagnosticMenu {
    @Nullable
    MachineDiagnosis getDiagnosis();
}
