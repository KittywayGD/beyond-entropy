package com.beyondentropy.entropicresearch.fluid;

/**
 * Contrat serveur pour les machines et multiblocks disposant d'un bouton Purge fluide dans leur GUI.
 */
public interface IFluidPurgeable {
    int PURGE_ALL_BUTTON = 0;

    void purgeAllFluids();
}
