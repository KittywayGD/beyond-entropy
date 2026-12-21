package com.beyondentropy.entropicresearch.compat;

import java.util.function.Predicate;

public interface BeePollinateGoalBridge {
    void entropic_research$setCapturedPredicate(Predicate<?> predicate);

    Predicate<?> entropic_research$getCapturedPredicate();
}
