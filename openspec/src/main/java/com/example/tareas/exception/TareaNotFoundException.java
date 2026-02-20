package com.example.tareas.exception;

public class TareaNotFoundException extends RuntimeException {

    public TareaNotFoundException(Long id) {
        super("Tarea con ID " + id + " no encontrada");
    }
}
