    package com.devsenior.salon.citas.model;

    import java.time.LocalDate;
    import java.time.LocalTime;
    import java.math.BigDecimal;
    import jakarta.persistence.CascadeType;

    import com.devsenior.salon.salon.model.Salon;
    import java.util.ArrayList;
    import java.util.List;

    import jakarta.persistence.*;
    import com.devsenior.salon.usuarios.model.Usuario;
    import com.devsenior.salon.clientes.model.Cliente;


    @Entity
    @Table(name = "citas")
    public class Cita {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(optional = false)
        @JoinColumn(name = "salon_id")
        private Salon salon;

        @ManyToOne(optional = false)
        @JoinColumn(name = "cliente_id")
        private Cliente cliente;

        @ManyToOne(optional = false)
        @JoinColumn(name = "estilista_id")
        private Usuario estilista;

        @Column(nullable = false)
        private LocalDate fecha;

        @Column(nullable = false)
        private LocalTime horaInicio;

        @Column(nullable = false)
        private LocalTime horaFin;

        @Column(name = "precio_acordado", nullable = false, precision = 10, scale = 2)
        private BigDecimal precioAcordado;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private EstadoCita estado;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private OrigenCita origen;

        @OneToMany(
                mappedBy = "cita",
                cascade = CascadeType.ALL,
                orphanRemoval = true)
        private List<DetalleCita> detalles = new ArrayList<>();
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Salon getSalon() { return salon; }
        public void setSalon(Salon salon) { this.salon = salon; }
        public Cliente getCliente() { return cliente; }
        public void setCliente(Cliente cliente) { this.cliente = cliente; }
        public Usuario getEstilista() { return estilista; }
        public void setEstilista(Usuario estilista) { this.estilista = estilista; }
        public LocalDate getFecha() { return fecha; }
        public void setFecha(LocalDate fecha) { this.fecha = fecha; }
        public LocalTime getHoraInicio() { return horaInicio; }
        public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
        public LocalTime getHoraFin() { return horaFin; }
        public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
        public BigDecimal getPrecioAcordado() { return precioAcordado; }
        public void setPrecioAcordado(BigDecimal precioAcordado) { this.precioAcordado = precioAcordado; }
        public EstadoCita getEstado() { return estado; }
        public void setEstado(EstadoCita estado) { this.estado = estado; }
        public OrigenCita getOrigen() { return origen; }
        public void setOrigen(OrigenCita origen) { this.origen = origen; }

        public List<DetalleCita> getDetalles() {
            return detalles;
        }

        public void setDetalles(List<DetalleCita> detalles) {
            this.detalles = detalles;
        }
    }
