package com.example.literalura.service;

public interface IDataConverter {
    <T> T obtenerDatos(String json, Class<T> classType);
}
