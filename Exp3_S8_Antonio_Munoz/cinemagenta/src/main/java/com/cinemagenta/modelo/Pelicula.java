package com.cinemagenta.modelo;

public class Pelicula {
    private int id;
    private String titulo;
    private String director;
    private int anio;
    private int duracion;
    private String genero;

    // Constructor vacío
    public Pelicula() {}

    // Constructor con todos los campos
    public Pelicula(int id, String titulo, String director, int anio, int duracion, String genero) {
        setId(id);
        setTitulo(titulo);
        setDirector(director);
        setAnio(anio);
        setDuracion(duracion);
        setGenero(genero);
    }
    
    // Getters y Setters
    //En los setters se agregan validaciones para los datos ingresados
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID no puede ser negativo");
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) 
            throw new IllegalArgumentException("El título no puede estar vacío");
        this.titulo = titulo.trim();
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        if (director == null || director.trim().isEmpty()) 
            throw new IllegalArgumentException("El director no puede estar vacío");
        this.director = director.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio < 1888) // Año de la primera pelicula de la historia
            throw new IllegalArgumentException("Año inválido para una película");
        this.anio = anio;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (duracion <= 0) 
            throw new IllegalArgumentException("Duración debe ser mayor a 0");
        this.duracion = duracion;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if (genero == null || genero.trim().isEmpty()) 
            throw new IllegalArgumentException("El género no puede estar vacío");
        this.genero = genero.trim();
    }
    
    @Override
    public String toString() {
        return "ID: " + id + ", Título: " + titulo + ", Director: " + director +
               ", Año: " + anio + ", Duración: " + duracion + " min, Género: " + genero;
    }
}