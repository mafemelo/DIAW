package com.example.sistemafilmes.controller;


import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.sistemafilmes.model.Filme;
import com.example.sistemafilmes.service.FilmeService;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/filmes")
public class FilmeController {

    private final FilmeService service;

    public FilmeController(FilmeService service) {
        this.service = service;
    }

     @GetMapping
    public List<Filme> listar() {
        return service.listarTodos();
    }

    @GetMapping("filtrar")
    public List<Filme> filtrar(
        @RequestParam String genero
    ) {
        return service.buscarPorGenero(genero);
    }
}