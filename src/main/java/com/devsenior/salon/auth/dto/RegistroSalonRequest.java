package com.devsenior.salon.auth.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

public class RegistroSalonRequest {

    @NotBlank
    private String nombreSalon;

    @NotBlank
    @JsonProperty("nombreDueño")
    private String nombreDueño;

    @NotBlank
    @JsonProperty("apellidoDueño")
    private String apellidoDueño;

    private String horaApertura;
    private String horaCierre;
    private Integer intervaloAgendaMinutos;

    public String getNombreSalon() {
        return nombreSalon;
    }

    public void setNombreSalon(String nombreSalon) {
        this.nombreSalon = nombreSalon;
    }

    public String getNombreDueño() {
        return nombreDueño;
    }

    public void setNombreDueño(String nombreDueño) {
        this.nombreDueño = nombreDueño;
    }

    public String getApellidoDueño() {
        return apellidoDueño;
    }

    public void setApellidoDueño(String apellidoDueño) {
        this.apellidoDueño = apellidoDueño;
    }

    public String getHoraApertura() {
        return horaApertura;
    }

    public void setHoraApertura(String horaApertura) {
        this.horaApertura = horaApertura;
    }

    public String getHoraCierre() {
        return horaCierre;
    }

    public void setHoraCierre(String horaCierre) {
        this.horaCierre = horaCierre;
    }

    public Integer getIntervaloAgendaMinutos() {
        return intervaloAgendaMinutos;
    }

    public void setIntervaloAgendaMinutos(Integer intervaloAgendaMinutos) {
        this.intervaloAgendaMinutos = intervaloAgendaMinutos;
    }
}
