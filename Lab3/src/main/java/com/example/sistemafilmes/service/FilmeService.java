package com.example.sistemafilmes.service;

import com.example.sistemafilmes.model.Filme;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FilmeService {

    private List<Filme> filmes = List.of(
        new Filme(1, "Interestelar", "Ficção"),
        new Filme(2, "Jogos Vorazes", "Ação"),
        new Filme(3, "Barbie", "Comédia"),
        new Filme(4, "Duna", "Ficção")
    );

    public List<Filme> listarTodos() {
        return filmes;
    }

    public List<Filme> buscarPorGenero(String genero) {
        return filmes.stream()
            .filter(f -> f.getGenero().equalsIgnoreCase(genero))
            .toList();
    }
}