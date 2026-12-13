package com.gobarber.domain.entities.interfaces;

import com.gobarber.domain.entities.modules.Name;

public record BarberProps(Name name, String email, String password, String location, String avatar) {

}
