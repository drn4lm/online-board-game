package com.omg.profile;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PublicGameStatsTest {
    private PublicGameStats stats;

    @BeforeEach
    void setUp() {
        stats = new PublicGameStats(100, 60, 30, 10, 0.6, 25.5, 15);
    }
}
