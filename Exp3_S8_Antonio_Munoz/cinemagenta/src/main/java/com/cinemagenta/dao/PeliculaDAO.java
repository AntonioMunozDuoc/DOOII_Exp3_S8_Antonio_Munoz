package com.cinemagenta.dao;

import com.cinemagenta.conexion.conexionDB;
import com.cinemagenta.modelo.Pelicula;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDAO {
    
    //Metodo para insertar una pelicula
    public boolean insertar(Pelicula p) {
        String call = "{ call sp_insertar_pelicula(?,?,?,?,?) }";
        try (Connection con = conexionDB.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setString(1, p.getTitulo());
            cs.setString(2, p.getDirector());
            cs.setInt(3, p.getAnio());
            cs.setInt(4, p.getDuracion());
            cs.setString(5, p.getGenero());
            cs.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //Metodo para listar peliculas en cartelera
    public List<Pelicula> listar() {
        List<Pelicula> lista = new ArrayList<>();
        String call = "{ call sp_listar_peliculas() }";
        try (Connection con = conexionDB.getConnection();
             CallableStatement cs = con.prepareCall(call);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(new Pelicula(
                    rs.getInt("id"),
                    rs.getString("titulo"),
                    rs.getString("director"),
                    rs.getInt("anio"),
                    rs.getInt("duracion"),
                    rs.getString("genero")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    //Metodo para modificar una pelicula de la cartelera
    public boolean modificar(Pelicula p) {
        String call = "{ call sp_modificar_pelicula(?,?,?,?,?,?) }";
        try (Connection con = conexionDB.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setInt(1, p.getId());
            cs.setString(2, p.getTitulo());
            cs.setString(3, p.getDirector());
            cs.setInt(4, p.getAnio());
            cs.setInt(5, p.getDuracion());
            cs.setString(6, p.getGenero());
            cs.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //Metodo para eliminar una pelicula de la cartelera
    public boolean eliminar(int id) {
        String call = "{ call sp_eliminar_pelicula(?) }";
        try (Connection con = conexionDB.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setInt(1, id);
            cs.execute();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //Metodo para buscar una pelicula con cualquiera de sus campos
    public List<Pelicula> buscar(Integer id, String titulo, String director, Integer anio,
                             Integer anioMin, Integer anioMax, String genero){
        List<Pelicula> lista = new ArrayList<>();
        String call = "{ call sp_buscar_peliculas(?,?,?,?,?,?,?) }";;
        try (Connection con = conexionDB.getConnection();
             CallableStatement cs = con.prepareCall(call)) {

            if (id == null) {
                cs.setNull(1, Types.INTEGER);
            }else cs.setInt(1, id);

            if (titulo == null || titulo.isEmpty()) {
                cs.setNull(2, Types.VARCHAR);
            }else cs.setString(2, titulo);

            if (director == null || director.isEmpty()){
                cs.setNull(3, Types.VARCHAR);
            }else cs.setString(3, director);
            
            if (anio == null){
                cs.setNull(4, Types.INTEGER);
            }else cs.setInt(4, anio);
            if (anioMin == null){
                cs.setNull(5, Types.INTEGER);
            }else cs.setInt(5, anioMin);
            if (anioMax == null){
                cs.setNull(6, Types.INTEGER);
            }else cs.setInt(6, anioMax);

            if (genero == null || genero.isEmpty()) {
                cs.setNull(7, Types.VARCHAR);
            }else cs.setString(7, genero);

            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                lista.add(new Pelicula(
                    rs.getInt("id"),
                    rs.getString("titulo"),
                    rs.getString("director"),
                    rs.getInt("anio"),
                    rs.getInt("duracion"),
                    rs.getString("genero")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}