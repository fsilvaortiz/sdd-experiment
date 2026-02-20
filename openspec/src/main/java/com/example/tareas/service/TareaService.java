package com.example.tareas.service;

import com.example.tareas.exception.TareaNotFoundException;
import com.example.tareas.model.Tarea;
import com.example.tareas.repository.TareaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TareaService {

    private final TareaRepository tareaRepository;

    public TareaService(TareaRepository tareaRepository) {
        this.tareaRepository = tareaRepository;
    }

    public Tarea crearTarea(Tarea tarea) {
        return tareaRepository.save(tarea);
    }

    public List<Tarea> listarTareas() {
        return tareaRepository.findAll();
    }

    public Tarea obtenerPorId(Long id) {
        return tareaRepository.findById(id)
                .orElseThrow(() -> new TareaNotFoundException(id));
    }

    public Tarea completarTarea(Long id) {
        Tarea tarea = obtenerPorId(id);
        tarea.setCompletada(true);
        return tareaRepository.save(tarea);
    }

    public void eliminarTarea(Long id) {
        if (!tareaRepository.existsById(id)) {
            throw new TareaNotFoundException(id);
        }
        tareaRepository.deleteById(id);
    }
}
