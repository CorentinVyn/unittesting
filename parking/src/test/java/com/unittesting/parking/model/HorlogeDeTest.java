package com.unittesting.parking.model;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

// une horloge qu'on peut avancer a la main dans les tests
class HorlogeDeTest extends Clock {

    private Instant maintenant;
    private final ZoneId zone;
    HorlogeDeTest(Instant depart, ZoneId zone) {
        this.maintenant = depart;
        this.zone = zone;
    }

    void advance(Duration duree) {
        maintenant = maintenant.plus(duree);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId nouvelleZone) {
        return new HorlogeDeTest(maintenant, nouvelleZone);
    }

    @Override
    public Instant instant() {
        return maintenant;
    }
}
