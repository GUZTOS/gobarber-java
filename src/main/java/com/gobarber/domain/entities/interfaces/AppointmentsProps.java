package com.gobarber.domain.entities.interfaces;

import java.time.Instant;

public record AppointmentsProps(String barberId, String userId, Instant solicitedDate) {}
