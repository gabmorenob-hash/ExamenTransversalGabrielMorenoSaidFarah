package cl.duoc.AnimeLista.model;

public abstract class Obra {
    private int id;
    private String codigo;
    private String nombre;
    private String genero;
    private double calificacion;
    private String estado;



    //Constructor
    public Obra(String codigo, String nombre, String genero, double calificacion, String estado) {
        setCodigo(codigo);
        setNombre(nombre);
        setGenero(genero);
        setCalificacion(calificacion);
        setEstado(estado);
    }

    //Getters
    public int getId() {
        return id;
    }
    public String getCodigo() {
        return codigo;
    }
    public String getNombre() {
        return nombre;
    }
    public String getGenero() {
        return genero;
    }
    public double getCalificacion() {
        return calificacion;
    }
    public String getEstado() {
        return estado;
    }
    //Setters
    public void setId(int id) {
        if (id < 0){
            throw new IllegalArgumentException("Id invalido");
        }
        this.id = id;
    }
    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("ANM-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato ANM-####, por ejemplo ANM-0001");
        }
        this.codigo = codigo;
    }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("Nombre invalido");
        }
        this.nombre = nombre;
    }
    public void setGenero(String genero) {
        if (genero == null || genero.trim().isEmpty()){
            throw new IllegalArgumentException("genero invalido");
        }
        this.genero = genero;
    }
    public void setCalificacion(double calificacion) {
        if (calificacion < 1.0 || calificacion > 10){
            throw new IllegalArgumentException("calificacion invalida");
        }
        this.calificacion = calificacion;
    }
    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()){
            throw new IllegalArgumentException("estado invalido");
        }
        this.estado = estado;
    }
    //Metodos
    public abstract String getTipo();
    public abstract double calcularDuracion();

}
