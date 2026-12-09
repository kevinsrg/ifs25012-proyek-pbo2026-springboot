package org.delcom.ifs25012springbootcsbot.domain.exception;

public class EntityNotFoundException extends DomainException {
    public EntityNotFoundException(String entity, int id) {
        super(entity + " dengan ID " + id + " tidak ditemukan");
    }
}
