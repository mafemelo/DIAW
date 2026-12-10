package com.example.sistemafilmes.model;

public class Filme {

    private int id;
    private String nome;
    private String genero;

    public Filme(int id, String nome, String genero) {
        this.id = id;
        this.nome = nome;
        this.genero = genero;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getGenero() {
        return genero;
    }
}