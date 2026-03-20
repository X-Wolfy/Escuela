package com.luis.escuela.mappers;

public interface CommonMapper<RQ, RS, E> {
    E requestToEntity(RQ request);

    RS entityToResponse(E entity);
}
