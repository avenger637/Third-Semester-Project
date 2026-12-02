package com.eventsphere.model;

public record User(int id, String name, String email, Role role) {
    @Override
    public String toString() {
        return name + " (" + role + ", #" + id + ")";
    }
}
