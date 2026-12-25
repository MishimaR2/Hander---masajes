package com.example.hander.Dao;

import com.example.hander.model.ServicioMasaje;
import java.util.List;

public interface ServicioMasajeDAO {
    List<ServicioMasaje> listarTodos() throws PersistenciaException;
    List<String> listarTiposUnicos() throws PersistenciaException;
    List<ServicioMasaje> listarPorTipo(String tipoMasaje) throws PersistenciaException;
}