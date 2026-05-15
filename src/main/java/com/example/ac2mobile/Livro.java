package com.example.ac2mobile;

public class Livro {
    private String id;
    private String titulo;
    private String autor;
    private String genero;
    private String ano;
    private String status;
    private boolean favorito;

    public Livro() {
    }

    public Livro(String id, String titulo, String autor, String genero, String ano, String status, boolean favorito) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.ano = ano;
        this.status = status;
        this.favorito = favorito;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getGenero() {
        return genero;
    }

    public String getAno() {
        return ano;
    }

    public String getStatus() {
        return status;
    }

    public boolean isFavorito() {
        return favorito;
    }
}