package com.devsenior.salon.servicios.dto;


public class ServicioResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private Long estilistaId;
    private String numerodeServiciosPrestados;
    private double precio;
    private String duracion;
    private String fechaCreacion;
    private String ClienteId;
    private String nombreCliente;
    private String Horario;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getEstilistaId() {
        return estilistaId;
    }

    public void setEstilistaId(Long estilistaId) {
        this.estilistaId = estilistaId;
    }

    public String getNumerodeServiciosPrestados() {
        return numerodeServiciosPrestados;
    }

    public void setNumerodeServiciosPrestados(String numerodeServiciosPrestados) {
        this.numerodeServiciosPrestados = numerodeServiciosPrestados;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getDuracion() {
        return duracion;
    }

    public void setDuracion(String duracion) {
        this.duracion = duracion;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getClienteId() {
        return ClienteId;
    }

    public void setClienteId(String clienteId) {
        ClienteId = clienteId;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getHorario() {
        return Horario;
    }

    public void setHorario(String horario) {
        Horario = horario;
    }
}
