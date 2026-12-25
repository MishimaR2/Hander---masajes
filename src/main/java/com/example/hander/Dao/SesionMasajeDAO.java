package com.example.hander.Dao;

import com.example.hander.model.SesionMasaje;
import java.util.List;

public interface SesionMasajeDAO {
    void guardar(SesionMasaje sesion) throws PersistenciaException;
    void actualizar(SesionMasaje sesion) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
    List<SesionMasaje> listarTodas() throws PersistenciaException;
}