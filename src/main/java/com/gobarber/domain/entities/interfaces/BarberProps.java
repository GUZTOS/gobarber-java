package com.gobarber.domain.entities.interfaces;

import com.gobarber.domain.entities.modules.Name;

public record BarberProps(Name name, String location, String description, boolean openAtNight, boolean openOnWeekends,
    String userId) {}
