package com.generation.lojagames.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.generation.lojagames.model.Categoria;
import com.generation.lojagames.repository.CategoriaRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    public List<Categoria> getAll() {
        return categoriaRepository.findAll();
    }

    public Optional<Categoria> getById(Long id) {
        return categoriaRepository.findById(id);
    }

    public List<Categoria> getByTipo(String tipo) {
        return categoriaRepository.findAllByTipoContainingIgnoreCase(tipo);
    }

    public Categoria create(Categoria categoria) {

        categoria.setId(null);

        return categoriaRepository.save(categoria);
    }

    public Optional<Categoria> update(Categoria categoria) {

        if (categoriaRepository.existsById(categoria.getId())) {
            return Optional.of(categoriaRepository.save(categoria));
        }

        return Optional.empty();
    }

    public boolean delete(Long id) {

        if (!categoriaRepository.existsById(id)) {
            return false;
        }

        categoriaRepository.deleteById(id);

        return true;
    }

}